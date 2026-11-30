const db = require('../db/sqlite');

async function buscarLogin(nome) {
  const stmt = db.prepare('SELECT nome, senha FROM login WHERE nome = ?');
  return stmt.get(nome) || null;
}

async function buscarVotoPorUsuario(nome) {
  const stmt = db.prepare('SELECT nome, id_filme, id_diretor FROM voto WHERE nome = ?');
  return stmt.get(nome) || null;
}

async function criarVoto({ nome, idFilme, idDiretor }) {

  const stmt = db.prepare(
    'INSERT INTO voto (nome, id_filme, id_diretor) VALUES (?, ?, ?)'
  );
  stmt.run(nome, idFilme, idDiretor);
  return buscarVotoPorUsuario(nome);
}

module.exports = {
  buscarLogin,
  buscarVotoPorUsuario,
  criarVoto,
};