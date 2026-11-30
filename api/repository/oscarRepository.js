const db = require('../db/sqlite');

async function buscarLogin(nome) {
  const stmt = db.prepare('SELECT nome, senha FROM login WHERE nome = ?');
  return stmt.get(nome) || null;
}

async function buscarVotoPorUsuarioETipo(nome, tipo) {
  const stmt = db.prepare(
    'SELECT nome, tipo, id_escolhido FROM voto WHERE nome = ? AND tipo = ?'
  );
  return stmt.get(nome, tipo) || null;
}

async function criarVoto({ nome, tipo, idEscolhido }) {
  const stmt = db.prepare(
    'INSERT INTO voto (nome, tipo, id_escolhido) VALUES (?, ?, ?)'
  );
  stmt.run(nome, tipo, idEscolhido);
  return buscarVotoPorUsuarioETipo(nome, tipo);
}

module.exports = {
  buscarLogin,
  buscarVotoPorUsuarioETipo,
  criarVoto,
};