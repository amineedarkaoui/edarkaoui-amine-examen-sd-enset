# Examen Systèmes Distribués Agentiques

| Champ | Détails |
| :--- | :--- |
| **Réalisé par** | Amine Edarkaoui |
| **Filière** | II-BDCC 3 |
| **Objet** | Preuve de concept (POC) bancaire : gestion des bénéficiaires, virements (CQRS & Event Sourcing) et assistant conversationnel (MCP) |

---

## Sommaire

- [Question 2 — Architecture technique et diagramme de classe global](#question-2--architecture-technique-et-diagramme-de-classe-global)
  - [2.1 Architecture technique](#21-architecture-technique)
  - [2.2 Diagramme de classe global](#22-diagramme-de-classe-global)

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
