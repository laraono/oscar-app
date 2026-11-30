const fs = require('node:fs');
const path = require('node:path');
const { DatabaseSync } = require('node:sqlite');

const dataDir = path.resolve(process.cwd(), 'data');
fs.mkdirSync(dataDir, { recursive: true });

const dbPath = path.join(dataDir, 'linx.sqlite');
const db = new DatabaseSync(dbPath);

db.exec(`
  CREATE TABLE IF NOT EXISTS login (
    nome TEXT PRIMARY KEY,
    senha TEXT NOT NULL
  );

  CREATE TABLE IF NOT EXISTS voto (
    nome TEXT NOT NULL,
    tipo TEXT NOT NULL CHECK (tipo IN ('filme', 'diretor')),
    id_escolhido TEXT NOT NULL,
    PRIMARY KEY (nome, tipo)
  );
`);

const countRow = db.prepare('SELECT COUNT(*) AS total FROM login').get();
if (countRow.total === 0) {
  const insert = db.prepare('INSERT INTO login (nome, senha) VALUES (?, ?)');
  insert.run('LARA', 'tads');
  insert.run('JOAO', 'tads1');
  insert.run('TECA', 'tads2');
  insert.run('RODRIGO', 'tads3');
  insert.run('PEDRO', 'tads4');
}

module.exports = db;