const db = require('./sqlite');

const buscarUsuario = (nome) =>
  new Promise((resolve, reject) => {
    db.get(
      'SELECT nome, senha, token FROM usuario WHERE nome = ?',
      [nome],
      (err, row) => {
        if (err) return reject(err);
        resolve(row || null);
      }
    );
  });

const buscarPorToken = (token) =>
  new Promise((resolve, reject) => {
    db.get(
      'SELECT nome, token FROM usuario WHERE token = ?',
      [token],
      (err, row) => {
        if (err) return reject(err);
        resolve(row || null);
      }
    );
  });

const salvarToken = (nome, token) =>
  new Promise((resolve, reject) => {
    db.run(
      'UPDATE usuario SET token = ? WHERE nome = ?',
      [token, nome],
      function (err) {
        if (err) return reject(err);
        resolve({ changes: this.changes });
      }
    );
  });

const removerToken = (token) =>
  new Promise((resolve, reject) => {
    db.run(
      'UPDATE usuario SET token = NULL WHERE token = ?',
      [token],
      function (err) {
        if (err) return reject(err);
        resolve({ changes: this.changes });
      }
    );
  });

const buscarVoto = (nome) =>
  new Promise((resolve, reject) => {
    db.get(
      'SELECT nome, diretor, filme FROM voto WHERE nome = ?',
      [nome],
      (err, row) => {
        if (err) return reject(err);
        resolve(row || null);
      }
    );
  });

const criarVoto = (nome, diretor, filme) =>
  new Promise((resolve, reject) => {
    db.run(
      'INSERT INTO voto (nome, diretor, filme) VALUES (?, ?, ?)',
      [nome, diretor, filme],
      async function (err) {
        if (err) return reject(err);
        try {
          const voto = await buscarVoto(nome);
          resolve(voto);
        } catch (buscaErr) {
          reject(buscaErr);
        }
      }
    );
  });

module.exports = {
  buscarUsuario,
  buscarPorToken,
  salvarToken,
  buscarVoto,
  criarVoto,
  removerToken
};