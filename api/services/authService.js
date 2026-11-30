const jwt = require('jsonwebtoken');
const { buscarLogin } = require('../repositories/oscarRepository');

const SECRET = process.env.JWT_SECRET || 'segredo';

async function logar(nome, senha) {
  const usuario = await buscarLogin(nome);

  if (!usuario || usuario.senha !== senha) {
    const err = new Error('Usuário ou senha inválidos');
    err.status = 401;
    throw err;
  }

  const token = jwt.sign({ nome: usuario.nome }, SECRET, { expiresIn: '1h' });
  return { token, usuario: usuario.nome };
}

function verificarToken(token) {
  return jwt.verify(token, SECRET);
}

module.exports = { logar, verificarToken };