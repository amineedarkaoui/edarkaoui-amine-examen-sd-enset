<div align="center">

<img src="docs/images/ENSET-logo.webp" alt="ENSET Mohammedia" width="220" />

### Université Hassan II de Casablanca — ENSET Mohammedia

**Module :** Systèmes Distribués et DevOps

---

# Examen Systèmes Distribués Agentiques

*Preuve de concept (POC) bancaire : microservices CQRS / Event Sourcing, assistant IA (MCP), pipeline DevOps & sécurité distribuée Keycloak*

<br />

| | |
| :--- | :--- |
| **Réalisé par** | Amine Edarkaoui |
| **Filière** | II-BDCC 3 |
| **Module** | Systèmes Distribués et DevOps |
| **Établissement** | ENSET Mohammedia |

</div>

<div style="page-break-after: always;"></div>

---

## Sommaire

- [Question 2 — Architecture technique et diagramme de classe global](#question-2--architecture-technique-et-diagramme-de-classe-global)
  - [2.1 Architecture technique](#21-architecture-technique)
  - [2.2 Diagramme de classe global](#22-diagramme-de-classe-global)
- [Question 3 — Service de gestion des bénéficiaires (`beneficiary-service`)](#question-3--service-de-gestion-des-bénéficiaires-beneficiary-service)
- [Question 4 — Service de gestion des virements (`transfer-service`)](#question-4--service-de-gestion-des-virements-transfer-service)
- [Question 5 — Assistant conversationnel (`chat-bot-service` & MCP)](#question-5--assistant-conversationnel-chat-bot-service--mcp)
- [Question 6 — Services techniques (`discovery-service`, `config-service`, `gateway-service`)](#question-6--services-techniques-discovery-service-config-service-gateway-service)
- [Question 7 — Interface web (`frontend` React)](#question-7--interface-web-frontend-react)
- [Question 8 — Pipeline DevOps (Docker, Docker Compose & CI/CD)](#question-8--pipeline-devops-docker-docker-compose--cicd)
- [Question 9 — Solution de sécurité distribuée (Keycloak, OAuth2 / OIDC & RBAC)](#question-9--solution-de-sécurité-distribuée-keycloak-oauth2--oidc--rbac)

---

## Question 2 — Architecture technique et diagramme de classe global

### 2.1 Architecture technique

![Architecture technique du système](docs/diagrams/architecture-technique.svg)

*Figure 2.1 — Architecture microservices distribuée basée sur Spring Boot, Spring Cloud, Axon Server et MCP.*

Source éditable : [architecture-technique.mmd](docs/diagrams/architecture-technique.mmd)

| Catégorie | Service / Composant | Rôle principal | Communication |
| :--- | :--- | :--- | :--- |
| **Client** | Web / Mobile UI (React) | Interface utilisateur de gestion bancaire et chat | HTTP / REST via API Gateway |
| **Technique** | `discovery-service` | Enregistrement et découverte dynamique (Eureka Server) | HTTP (Eureka Registry) |
| **Technique** | `gateway-service` | Routage réactif des requêtes (Spring Cloud Gateway) | HTTP / REST |
| **Technique** | `config-service` | Gestion centralisée de la configuration (Spring Cloud Config) | HTTP (Config Client) |
| **Sécurité** | Keycloak / OAuth2 | Authentification OIDC et contrôle d'accès par JWT | OAuth2 / JWT |
| **Fonctionnel** | `beneficiary-service` | Gestion des bénéficiaires (CQRS & Event Sourcing) | REST + Axon gRPC + H2/PG |
| **Fonctionnel** | `transfer-service` | Gestion des virements et cycle de vie des états (CQRS & ES) | REST + Axon gRPC + H2/PG |
| **IA / Agent** | `chat-bot-service` | Assistant conversationnel interrogeant les modèles de lecture | REST + MCP (Lecture seule) |
| **Infrastructure** | Axon Server | Bus de messages (Commands/Events/Queries) et Event Store | gRPC |

---

### 2.2 Diagramme de classe global

![Diagramme de classe global](docs/diagrams/diagramme-classes-global.svg)

*Figure 2.2 — Diagramme de classe global illustrant les entités de lecture, agrégats d'écriture, commandes, événements et outils MCP.*

Source éditable : [diagramme-classes-global.puml](docs/diagrams/diagramme-classes-global.puml)

- **Séparation CQRS / Event Sourcing :** Chaque microservice métier sépare le modèle d'écriture (`BeneficiaryAggregate`, `TransferAggregate`) qui valide les règles métier et émet des événements immuables, du modèle de lecture (`Beneficiary`, `Transfer`) mis à jour par projection Axon.
- **Découplage inter-services :** `Transfer` référence `Beneficiary` uniquement via son identifiant logique `beneficiaryId`.
- **Intégration MCP :** `chat-bot-service` expose un agent (`ChatBotAgent`) qui consomme exclusivement les endpoints de lecture via `BankingMcpClient`.

---

## Question 3 — Service de gestion des bénéficiaires (`beneficiary-service`)

### 3.1 Conception CQRS & Event Sourcing

Le module [`beneficiary-service`](beneficiary-service/pom.xml) implémente la gestion des bénéficiaires selon les patterns **CQRS** et **Event Sourcing** avec **Axon Framework** et **Axon Server** (port `8081`, base H2 en mémoire pour la lecture) :

- **Côté Commande (Write) :** `BeneficiaryCommandController` envoie `CreateBeneficiaryCommand` via `CommandGateway`. L'agrégat `BeneficiaryAggregate` vérifie la présence des champs obligatoires ainsi que la validité du RIB via la méthode privée `isValidRib(String rib)` (simulant le service REST de validation : 24 chiffres et préfixe différent de `000`), puis applique `BeneficiaryCreatedEvent`.
- **Côté Requête (Read) :** `BeneficiaryEventHandler` écoute `BeneficiaryCreatedEvent` et projette l'entité `Beneficiary` (`PHYSIQUE` ou `MORALE`) dans H2 via `BeneficiaryRepository`. `BeneficiaryQueryController` interroge `BeneficiaryQueryHandler` via `QueryGateway`.

### 3.2 Endpoints REST

| Méthode | Endpoint | Description | Code attendu |
| :--- | :--- | :--- | :--- |
| `POST` | `/commands/beneficiaries` | Créer un bénéficiaire après validation du RIB | `201 Created` / `400 Bad Request` |
| `GET` | `/queries/beneficiaries` | Lister tous les bénéficiaires | `200 OK` |
| `GET` | `/queries/beneficiaries/{id}` | Consulter un bénéficiaire par son identifiant | `200 OK` / `404 Not Found` |

### 3.3 Tests et validation

![Création d'un bénéficiaire valide](docs/screenshots/q3-create-beneficiary-success.png)

*Figure 3.1 — Création réussie d'un bénéficiaire via `POST /commands/beneficiaries` (`201 Created`).*

![Rejet d'un RIB invalide](docs/screenshots/q3-create-beneficiary-invalid-rib.png)

*Figure 3.2 — Validation métier : rejet de la commande lorsque le RIB est invalide (`400 Bad Request`).*

![Consultation des bénéficiaires](docs/screenshots/q3-query-beneficiaries.png)

*Figure 3.3 — Projection côté lecture retournant la liste des bénéficiaires enregistrés (`GET /queries/beneficiaries`).*

![Événements dans Axon Server](docs/screenshots/q3-axon-server-events.png)

*Figure 3.4 — Visualisation des événements `BeneficiaryCreatedEvent` dans l'Event Store d'Axon Server.*

---

## Question 4 — Service de gestion des virements (`transfer-service`)

### 4.1 Conception CQRS, Event Sourcing et règles métier

Le module [`transfer-service`](transfer-service/pom.xml) gère le cycle de vie des virements (`NORMAL` ou `INSTANTANE`) sur le port `8082` avec Axon Server et une base H2 pour les projections :

- **Validation à la création (`CreateTransferCommand`) :** le montant doit être strictement supérieur à `100 DH`, et le solde du compte source est vérifié via la méthode privée `hasSufficientBalance` (plafond simulé à `10 000 DH`). Tout virement valide est initialisé à l'état `PENDING` via `TransferCreatedEvent`.
- **Transitions d'état (`UpdateTransferStatusCommand`) :** l'agrégat `TransferAggregate` applique `TransferStatusUpdatedEvent` uniquement pour les transitions autorisées :
  - `PENDING` → `EXECUTED`, `REJECTED` ou `CANCELED`.
  - Les états `EXECUTED`, `REJECTED` et `CANCELED` sont terminaux : toute transition ultérieure est rejetée.

### 4.2 Endpoints REST

| Méthode | Endpoint | Description | Code attendu |
| :--- | :--- | :--- | :--- |
| `POST` | `/commands/transfers` | Créer un virement (`PENDING`) avec validation métier | `201 Created` / `400 Bad Request` |
| `PUT` | `/commands/transfers/{id}/status` | Mettre à jour l'état du virement | `200 OK` / `400 Bad Request` |
| `GET` | `/queries/transfers` | Lister tous les virements | `200 OK` |
| `GET` | `/queries/transfers/{id}` | Consulter un virement par identifiant | `200 OK` / `404 Not Found` |
| `GET` | `/queries/transfers/beneficiary/{beneficiaryId}` | Lister les virements d'un bénéficiaire | `200 OK` |

### 4.3 Tests et validation

![Création d'un virement valide](docs/screenshots/q4-create-transfer-success.png)

*Figure 4.1 — Création réussie d'un virement à l'état initial `PENDING` via `POST /commands/transfers` (`201 Created`).*

![Rejet de virements invalides](docs/screenshots/q4-create-transfer-validation-errors.png)

*Figure 4.2 — Validation métier : rejet d'un montant ≤ 100 DH et d'un solde insuffisant (`400 Bad Request`).*

![Transition d'état autorisée vers EXECUTED](docs/screenshots/q4-transfer-status-executed.png)

*Figure 4.3 — Transition d'état autorisée (`PENDING → EXECUTED`) via `PUT /commands/transfers/{id}/status` (`200 OK`).*

![Rejet d'une transition d'état interdite](docs/screenshots/q4-transfer-status-invalid-transition.png)

*Figure 4.4 — Rejet d'une transition interdite depuis un état terminal (`EXECUTED → CANCELED`, `400 Bad Request`).*

![Consultation des virements](docs/screenshots/q4-query-transfers.png)

*Figure 4.5 — Consultation des virements projetés côté lecture (`GET /queries/transfers`).*

---

## Question 5 — Assistant conversationnel (`chat-bot-service` & MCP)

### 5.1 Intégration du protocole MCP (Model Context Protocol)

L'assistant conversationnel [`chat-bot-service`](chat-bot-service/pom.xml) (port `8083`) s'appuie sur **Spring AI** (modèle OpenAI `gpt-4o-mini`) et le client **MCP** (SSE) pour interroger en lecture seule les modèles de projection des deux microservices métier :

- **Serveur MCP `beneficiary-service` (`8081`) :** expose les outils `getAllBeneficiaries` et `getBeneficiaryById` via `BeneficiaryMcpTools` (interrogeant Axon `QueryGateway`).
- **Serveur MCP `transfer-service` (`8082`) :** expose les outils `getAllTransfers`, `getTransferById` et `getTransfersByBeneficiary` via `TransferMcpTools`.
- **Agent `BankingChatAgent` :** découvre dynamiquement les outils MCP via `ToolCallbackProvider` et les associe au `ChatClient` pour répondre aux requêtes en langage naturel.

### 5.2 Endpoints REST

| Méthode | Endpoint | Description | Code attendu |
| :--- | :--- | :--- | :--- |
| `GET` | `/chat/tools` | Lister les outils MCP découverts sur les services métier | `200 OK` |
| `POST` | `/chat` | Poser une question en langage naturel (`{"question": "..."}`) | `200 OK` |
| `GET` | `/chat?question=...` | Poser une question en paramètre de requête | `200 OK` |

### 5.3 Tests et validation

![Découverte des outils MCP](docs/screenshots/q5-mcp-tools-discovery.png)

*Figure 5.1 — Liste des outils MCP découverts dynamiquement via `GET /chat/tools`.*

![Consultation des bénéficiaires via le chatbot](docs/screenshots/q5-chatbot-beneficiaries.png)

*Figure 5.2 — Réponse de l'assistant conversationnel interrogeant `beneficiary-service` via MCP.*

![Consultation des virements via le chatbot](docs/screenshots/q5-chatbot-transfers.png)

*Figure 5.3 — Réponse de l'assistant conversationnel interrogeant `transfer-service` via MCP.*

---

## Question 6 — Services techniques (`discovery-service`, `config-service`, `gateway-service`)

### 6.1 Architecture d'infrastructure Spring Cloud

Les trois services techniques assurent la découverte dynamique, la configuration centralisée et le routage réactif des microservices :

- **`discovery-service` (`8761`) :** Serveur Eureka (`@EnableEurekaServer`) centralisant l'enregistrement de tous les microservices (`BENEFICIARY-SERVICE`, `TRANSFER-SERVICE`, `CHAT-BOT-SERVICE`, `CONFIG-SERVICE`, `GATEWAY-SERVICE`).
- **`config-service` (`8888`) :** Serveur Spring Cloud Config (`@EnableConfigServer`, profil `native` sur `classpath:/config-repo`) distribuant les propriétés partagées et spécifiques à chaque microservice.
- **`gateway-service` (`8880`) :** Passerelle réactive Spring Cloud Gateway avec équilibrage de charge (`lb://`), CORS global et routage dynamique via Eureka. *(Port `8880` retenu pour éviter tout conflit avec Jenkins sur `8080`.)*

### 6.2 Table de routage de la passerelle

| Route ID | URI cible | Prédicats de chemin |
| :--- | :--- | :--- |
| `beneficiary-service` | `lb://beneficiary-service` | `/commands/beneficiaries/**`, `/queries/beneficiaries/**` |
| `transfer-service` | `lb://transfer-service` | `/commands/transfers/**`, `/queries/transfers/**` |
| `chat-bot-service` | `lb://chat-bot-service` | `/chat`, `/chat/**` |

### 6.3 Tests et validation

![Tableau de bord Eureka](docs/screenshots/q6-eureka-dashboard.png)

*Figure 6.1 — Tableau de bord Eureka (`http://localhost:8761`) affichant les microservices enregistrés.*

![Configuration centralisée via Config Service](docs/screenshots/q6-config-service-response.png)

*Figure 6.2 — Réponse JSON de `config-service` pour `beneficiary-service` (`http://localhost:8888/beneficiary-service/default`).*

![Routage via API Gateway](docs/screenshots/q6-gateway-routing.png)

*Figure 6.3 — Accès aux données métier via la passerelle API réactive (`http://localhost:8880/queries/beneficiaries`).*

---

## Question 7 — Interface web (`frontend` React)

### 7.1 Intégration avec la passerelle API

L'interface web minimaliste développée avec **React** et **Vite** ([frontend/package.json](frontend/package.json)) consomme l'ensemble des microservices exclusivement via la passerelle API `gateway-service` (`http://localhost:8880`) à travers trois vues simples :

- **Bénéficiaires :** création (avec retour visuel de la validation du RIB) et tableau de consultation.
- **Virements :** création d'un virement vers un bénéficiaire, affichage des états (`PENDING`, `EXECUTED`, `REJECTED`, `CANCELED`) et boutons d'action sur les virements en attente.
- **Assistant IA (MCP) :** interface de messagerie connectée à `chat-bot-service` via `/chat`.

### 7.2 Tests et validation

![Interface React — Bénéficiaires](docs/screenshots/q7-ui-beneficiaries.png)

*Figure 7.1 — Onglet Bénéficiaires de l'interface web React.*

![Interface React — Virements](docs/screenshots/q7-ui-transfers.png)

*Figure 7.2 — Onglet Virements avec création et transitions d'état depuis l'interface web.*

![Interface React — Assistant IA MCP](docs/screenshots/q7-ui-chatbot.png)

*Figure 7.3 — Onglet Assistant IA (MCP) répondant aux questions bancaires depuis l'interface web.*

---

## Question 8 — Pipeline DevOps (Docker, Docker Compose & CI/CD)

### 8.1 Architecture du pipeline CI/CD

![Pipeline DevOps CI/CD](docs/diagrams/pipeline-devops.svg)

*Figure 8.1 — Chaîne CI/CD automatisée avec GitHub Actions et déploiement Docker Compose.*

Source éditable : [pipeline-devops.mmd](docs/diagrams/pipeline-devops.mmd)

### 8.2 Conteneurisation et orchestration

- **Dockerfiles :** chaque microservice Spring Boot utilise l'image légère `eclipse-temurin:21-jre-alpine` ; le frontend React ([frontend/Dockerfile](frontend/Dockerfile)) utilise un build multi-étapes (`node:20-alpine` → `nginx:alpine`).
- **Orchestration ([docker-compose.yml](docker-compose.yml)) :** déploie les 8 conteneurs (`axon-server`, `discovery-service`, `config-service`, `beneficiary-service`, `transfer-service`, `chat-bot-service`, `gateway-service`, `frontend`) sur le réseau bridge `banking-net`.
- **Pipeline CI/CD ([ci-cd.yml](.github/workflows/ci-cd.yml)) :** automatise à chaque `push` / `pull_request` les étapes suivantes :
  1. `build-and-test-backend` : compilation, vérification et packaging Maven (JDK 21).
  2. `build-frontend` : installation des dépendances et build Vite/React (Node 20).
  3. `docker-build` : validation de `docker-compose.yml` et construction des 7 images Docker.
  4. `deploy` : déploiement automatisé de la stack via `docker compose up -d --build` sur `main` / `master`.

### 8.3 Validation

![État des conteneurs Docker Compose](docs/screenshots/q8-docker-compose-ps.png)

*Figure 8.2 — Stack complète de conteneurs en cours d'exécution (Podman Desktop / Docker Compose).*

![Pipeline GitHub Actions](docs/screenshots/q8-ci-cd-pipeline.png)

*Figure 8.3 — Exécution des étapes du pipeline CI/CD dans GitHub Actions.*

---

## Question 9 — Solution de sécurité distribuée (Keycloak, OAuth2 / OIDC & RBAC)

### 9.1 Architecture de sécurité

![Architecture de sécurité distribuée](docs/diagrams/architecture-securite.svg)

*Figure 9.1 — Architecture de sécurité distribuée basée sur Keycloak (OAuth2 / OIDC), validation JWT sans état et contrôle d'accès RBAC.*

Source éditable : [architecture-securite.mmd](docs/diagrams/architecture-securite.mmd)

### 9.2 Mécanismes implémentés

1. **Authentification centralisée (Keycloak / OpenID Connect) :**
   - Déploiement de Keycloak (`quay.io/keycloak/keycloak:26.0`, port `8180`) avec import automatique du royaume [`banking-realm.json`](keycloak/banking-realm.json).
   - Client public `banking-frontend` intégré dans React via `keycloak-js` (`onLoad: 'check-sso'`, flux Authorization Code + PKCE).
   - Possibilité d'activer l'authentification à deux facteurs (**2FA / TOTP** via Google Authenticator) et des politiques de mots de passe au niveau du royaume.
2. **Contrôle d'accès basé sur les rôles (RBAC & JWT) :**
   - Chaque microservice (`beneficiary-service`, `transfer-service`, `chat-bot-service`) et la passerelle (`gateway-service`) agissent en tant que **OAuth2 Resource Server** sans état (`SessionCreationPolicy.STATELESS`) en vérifiant la signature RSA des jetons JWT via l'endpoint JWKS de Keycloak.
   - `JwtAuthConverter` extrait les rôles du claim `realm_access.roles` (`USER`, `ADMIN`) pour alimenter `@PreAuthorize` :
     - `USER` et `ADMIN` : consultation et création des bénéficiaires, création de virements, utilisation de l'assistant IA.
     - `ADMIN` uniquement : modification d'état des virements (`PUT /commands/transfers/{id}/status`).
3. **Protection des communications inter-services :**
   - Propagation du jeton `Authorization: Bearer <JWT>` depuis le client vers `gateway-service` puis vers les services métier (et via `RequestInterceptor` pour d'éventuels appels synchrones OpenFeign).
   - Authentification machine-à-machine (`grant_type=client_credentials`) prévue pour les appels techniques sans contexte utilisateur.
   - Isolation des services internes dans le réseau Docker privé `banking-net` et chiffrement TLS (`HTTPS`) recommandé en production.

### 9.3 Validation et tests de sécurité

![Configuration du royaume Keycloak](docs/screenshots/q9-keycloak-realm.png)

*Figure 9.2 — Royaume `banking-realm` dans Keycloak avec les rôles (`USER`, `ADMIN`) et utilisateurs configurés.*

![Rejet sans jeton JWT (401 Unauthorized)](docs/screenshots/q9-rbac-401-unauthorized.png)

*Figure 9.3 — Rejet d'une requête non authentifiée vers `gateway-service` (`401 Unauthorized`).*

![Accès autorisé avec rôle USER (200 OK)](docs/screenshots/q9-rbac-200-authorized.png)

*Figure 9.4 — Accès autorisé à la lecture avec un jeton JWT valide portant le rôle `USER` (`200 OK`).*

![Refus RBAC rôle insuffisant (403 Forbidden)](docs/screenshots/q9-rbac-403-forbidden.png)

*Figure 9.5 — Contrôle d'accès RBAC : refus de modification d'état pour le rôle `USER` (`403 Forbidden`, réservé à `ADMIN`).*

![Authentification Keycloak dans l'interface React](docs/screenshots/q9-ui-keycloak-login.png)

*Figure 9.6 — Interface web React authentifiée via Keycloak affichant l'utilisateur connecté et ses rôles.*
