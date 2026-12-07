import React, { useEffect, useState } from 'react';
import keycloak from './keycloak.js';
import {
  askChatbot,
  createBeneficiary,
  createTransfer,
  getBeneficiaries,
  getTransfers,
  updateTransferStatus,
} from './api.js';

function renderInline(text) {
  const parts = text.split(/(\*\*[^*]+\*\*|`[^`]+`|\*[^*]+\*)/g);
  return parts.map((part, i) => {
    if (part.startsWith('**') && part.endsWith('**')) {
      return <strong key={i}>{part.slice(2, -2)}</strong>;
    }
    if (part.startsWith('`') && part.endsWith('`')) {
      return <code key={i}>{part.slice(1, -1)}</code>;
    }
    if (part.startsWith('*') && part.endsWith('*')) {
      return <em key={i}>{part.slice(1, -1)}</em>;
    }
    return part;
  });
}

function renderFormattedText(text) {
  return text.split('\n').map((line, idx, arr) => (
    <React.Fragment key={idx}>
      {renderInline(line)}
      {idx < arr.length - 1 && <br />}
    </React.Fragment>
  ));
}

export default function App() {
  const [authReady, setAuthReady] = useState(false);
  const [authenticated, setAuthenticated] = useState(false);
  const [tab, setTab] = useState('beneficiaries');
  const [beneficiaries, setBeneficiaries] = useState([]);
  const [transfers, setTransfers] = useState([]);
  const [feedback, setFeedback] = useState(null);

  const [bForm, setBForm] = useState({ nom: '', prenom: '', rib: '', type: 'PHYSIQUE' });
  const [tForm, setTForm] = useState({
    beneficiaryId: '',
    sourceRib: '190780211111111111111111',
    montant: '',
    description: '',
    type: 'NORMAL',
  });

  const [question, setQuestion] = useState('');
  const [messages, setMessages] = useState([]);
  const [loadingChat, setLoadingChat] = useState(false);

  const username = keycloak.tokenParsed?.preferred_username || '';
  const roles = keycloak.tokenParsed?.realm_access?.roles || [];
  const isAdmin = roles.includes('ADMIN');

  const loadData = async () => {
    try {
      const [b, t] = await Promise.all([getBeneficiaries(), getTransfers()]);
      setBeneficiaries(b);
      setTransfers(t);
      if (b.length > 0 && !tForm.beneficiaryId) {
        setTForm((prev) => ({ ...prev, beneficiaryId: b[0].id }));
      }
    } catch (err) {
      setFeedback({ ok: false, text: err.message });
    }
  };

  useEffect(() => {
    keycloak
      .init({ onLoad: 'check-sso', checkLoginIframe: false })
      .then((auth) => {
        setAuthenticated(auth);
        setAuthReady(true);
        if (auth) loadData();
      })
      .catch(() => {
        setAuthReady(true);
        setFeedback({ ok: false, text: 'Keycloak indisponible sur http://localhost:8180' });
      });
  }, []);

  const handleCreateBeneficiary = async (e) => {
    e.preventDefault();
    setFeedback(null);
    try {
      const res = await createBeneficiary(bForm);
      setFeedback({ ok: true, text: `${res.message} (ID: ${res.id})` });
      setBForm({ nom: '', prenom: '', rib: '', type: 'PHYSIQUE' });
      setTimeout(loadData, 400);
    } catch (err) {
      setFeedback({ ok: false, text: err.message });
    }
  };

  const handleCreateTransfer = async (e) => {
    e.preventDefault();
    setFeedback(null);
    try {
      const res = await createTransfer({ ...tForm, montant: Number(tForm.montant) });
      setFeedback({ ok: true, text: `${res.message} (${res.etat})` });
      setTForm((prev) => ({ ...prev, montant: '', description: '' }));
      setTimeout(loadData, 400);
    } catch (err) {
      setFeedback({ ok: false, text: err.message });
    }
  };

  const handleStatusChange = async (id, status) => {
    setFeedback(null);
    try {
      const res = await updateTransferStatus(id, status);
      setFeedback({ ok: true, text: `${res.message} → ${res.etat}` });
      setTimeout(loadData, 400);
    } catch (err) {
      setFeedback({ ok: false, text: err.message });
    }
  };

  const handleAsk = async (qText) => {
    const q = (qText ?? question).trim();
    if (!q) return;
    setQuestion('');
    setMessages((prev) => [...prev, { role: 'user', text: q }]);
    setLoadingChat(true);
    try {
      const res = await askChatbot(q);
      setMessages((prev) => [...prev, { role: 'bot', text: res.answer }]);
    } catch (err) {
      setMessages((prev) => [...prev, { role: 'bot', text: `Erreur : ${err.message}` }]);
    } finally {
      setLoadingChat(false);
    }
  };

  return (
    <div className="container">
      <header>
        <div>
          <h1>Banque Digitale</h1>
          <span className="subtitle">Gateway API : http://localhost:8880</span>
        </div>
        <div className="auth-bar">
          {authReady && authenticated ? (
            <>
              <span className="badge">{username} ({roles.filter((r) => r === 'USER' || r === 'ADMIN').join(', ')})</span>
              <button className="btn-muted" onClick={() => keycloak.logout()}>Déconnexion</button>
            </>
          ) : (
            <button onClick={() => keycloak.login()}>Se connecter (Keycloak)</button>
          )}
        </div>
      </header>

      {feedback && (
        <div className={`alert ${feedback.ok ? 'alert-ok' : 'alert-err'}`}>{feedback.text}</div>
      )}

      {!authenticated ? (
        <section className="card">
          <h2>Authentification requise</h2>
          <p className="subtitle">Connectez-vous avec Keycloak (`user1` / `1234` ou `admin` / `1234`) pour accéder aux services bancaires.</p>
          <button onClick={() => keycloak.login()}>Se connecter via Keycloak (OIDC)</button>
        </section>
      ) : (
        <>
          <nav className="tabs">
            <button className={`tab ${tab === 'beneficiaries' ? 'active' : ''}`} onClick={() => { setTab('beneficiaries'); setFeedback(null); }}>
              Bénéficiaires
            </button>
            <button className={`tab ${tab === 'transfers' ? 'active' : ''}`} onClick={() => { setTab('transfers'); setFeedback(null); }}>
              Virements
            </button>
            <button className={`tab ${tab === 'chat' ? 'active' : ''}`} onClick={() => { setTab('chat'); setFeedback(null); }}>
              Assistant IA (MCP)
            </button>
          </nav>

          {tab === 'beneficiaries' && (
            <>
              <section className="card">
                <h2>Nouveau bénéficiaire</h2>
                <form onSubmit={handleCreateBeneficiary}>
                  <div className="form-grid">
                    <input placeholder="Nom" value={bForm.nom} onChange={(e) => setBForm({ ...bForm, nom: e.target.value })} required />
                    <input placeholder="Prénom" value={bForm.prenom} onChange={(e) => setBForm({ ...bForm, prenom: e.target.value })} required />
                    <input placeholder="RIB (24 chiffres)" value={bForm.rib} onChange={(e) => setBForm({ ...bForm, rib: e.target.value })} required />
                    <select value={bForm.type} onChange={(e) => setBForm({ ...bForm, type: e.target.value })}>
                      <option value="PHYSIQUE">PHYSIQUE</option>
                      <option value="MORALE">MORALE</option>
                    </select>
                  </div>
                  <button type="submit">Créer</button>
                </form>
              </section>

              <section className="card">
                <h2>Liste des bénéficiaires ({beneficiaries.length})</h2>
                <table>
                  <thead>
                    <tr>
                      <th>Nom</th>
                      <th>Prénom</th>
                      <th>RIB</th>
                      <th>Type</th>
                    </tr>
                  </thead>
                  <tbody>
                    {beneficiaries.map((b) => (
                      <tr key={b.id}>
                        <td>{b.nom}</td>
                        <td>{b.prenom}</td>
                        <td>{b.rib}</td>
                        <td><span className="badge">{b.type}</span></td>
                      </tr>
                    ))}
                  </tbody>
                </table>
              </section>
            </>
          )}

          {tab === 'transfers' && (
            <>
              <section className="card">
                <h2>Nouveau virement</h2>
                <form onSubmit={handleCreateTransfer}>
                  <div className="form-grid">
                    <select value={tForm.beneficiaryId} onChange={(e) => setTForm({ ...tForm, beneficiaryId: e.target.value })} required>
                      <option value="">-- Bénéficiaire --</option>
                      {beneficiaries.map((b) => (
                        <option key={b.id} value={b.id}>{b.nom} {b.prenom}</option>
                      ))}
                    </select>
                    <input placeholder="RIB source" value={tForm.sourceRib} onChange={(e) => setTForm({ ...tForm, sourceRib: e.target.value })} required />
                    <input type="number" placeholder="Montant (> 100 DH)" value={tForm.montant} onChange={(e) => setTForm({ ...tForm, montant: e.target.value })} required />
                    <input placeholder="Description" value={tForm.description} onChange={(e) => setTForm({ ...tForm, description: e.target.value })} />
                    <select value={tForm.type} onChange={(e) => setTForm({ ...tForm, type: e.target.value })}>
                      <option value="NORMAL">NORMAL</option>
                      <option value="INSTANTANE">INSTANTANE</option>
                    </select>
                  </div>
                  <button type="submit">Envoyer le virement</button>
                </form>
              </section>

              <section className="card">
                <h2>Liste des virements ({transfers.length})</h2>
                <table>
                  <thead>
                    <tr>
                      <th>Bénéficiaire ID</th>
                      <th>Montant</th>
                      <th>Type</th>
                      <th>État</th>
                      <th>Actions</th>
                    </tr>
                  </thead>
                  <tbody>
                    {transfers.map((t) => (
                      <tr key={t.id}>
                        <td>{t.beneficiaryId.slice(0, 8)}…</td>
                        <td>{t.montant} DH</td>
                        <td>{t.type}</td>
                        <td><span className={`badge badge-${t.etat}`}>{t.etat}</span></td>
                        <td>
                          {t.etat === 'PENDING' && isAdmin && (
                            <>
                              <button className="btn-sm btn-ok" onClick={() => handleStatusChange(t.id, 'EXECUTED')}>Exécuter</button>
                              <button className="btn-sm btn-warn" onClick={() => handleStatusChange(t.id, 'REJECTED')}>Rejeter</button>
                              <button className="btn-sm btn-muted" onClick={() => handleStatusChange(t.id, 'CANCELED')}>Annuler</button>
                            </>
                          )}
                        </td>
                      </tr>
                    ))}
                  </tbody>
                </table>
              </section>
            </>
          )}

          {tab === 'chat' && (
            <section className="card">
              <h2>Assistant conversationnel bancaire (MCP)</h2>
              <div className="quick-prompts">
                <button type="button" onClick={() => handleAsk('Liste moi tous les bénéficiaires enregistrés')}>
                  Lister les bénéficiaires
                </button>
                <button type="button" onClick={() => handleAsk('Quels sont les virements effectués et leurs états ?')}>
                  Voir les virements
                </button>
              </div>
              <div className="chat-box">
                {messages.length === 0 && (
                  <div className="subtitle">Posez une question sur vos bénéficiaires ou vos virements…</div>
                )}
                {messages.map((m, idx) => (
                  <div key={idx} className={`msg ${m.role === 'user' ? 'msg-user' : 'msg-bot'}`}>
                    {m.role === 'bot' ? renderFormattedText(m.text) : m.text}
                  </div>
                ))}
                {loadingChat && <div className="msg msg-bot">Réflexion en cours…</div>}
              </div>
              <form className="chat-input" onSubmit={(e) => { e.preventDefault(); handleAsk(); }}>
                <input
                  placeholder="Posez votre question…"
                  value={question}
                  onChange={(e) => setQuestion(e.target.value)}
                />
                <button type="submit" disabled={loadingChat}>Envoyer</button>
              </form>
            </section>
          )}
        </>
      )}
    </div>
  );
}
