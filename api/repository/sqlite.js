const fs = require('node:fs');
const path = require('node:path');
const sqlite3 = require('sqlite3').verbose();

fs.mkdirSync('data', { recursive: true });
const dbPath = path.join('data', 'linx.sqlite');

const db = new sqlite3.Database(dbPath);

db.serialize(() => {
  db.run('PRAGMA foreign_keys = ON');

  db.run(`
    CREATE TABLE IF NOT EXISTS usuario (
      nome TEXT PRIMARY KEY NOT NULL,
      senha TEXT NOT NULL,
      token INTEGER UNIQUE
    )
  `);

  db.run(`
    CREATE TABLE IF NOT EXISTS voto (
    nome TEXT NOT NULL,
    id_recurso TEXT NOT NULL,
    tipo TEXT NOT NULL CHECK (tipo IN ('filme', 'diretor')),
    PRIMARY KEY (nome, tipo),
    FOREIGN KEY (nome) REFERENCES usuario(nome)
  )
  `);

  db.get('SELECT COUNT(*) AS total FROM usuario', (err, row) => {
    if (err || !row || row.total > 0) return;

    const insUser = db.prepare('INSERT INTO usuario (nome, senha, token) VALUES (?, ?, ?)');
    insUser.run('LARA', 'tads', 17);
    insUser.run('JOAO', 'tads1', null);
    insUser.run('TECA', 'tads2', null);
    insUser.run('RODRIGO', 'tads3', null);
    insUser.run('PEDRO', 'tads4', null);
    insUser.finalize();

    db.run(
      'INSERT OR IGNORE INTO voto (nome, id_recurso, tipo) VALUES (?, ?, ?)',
      ['LARA', '1', 'diretor']
    );
  });
});

module.exports = db;