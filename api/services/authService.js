const crypto = require('node:crypto');
const repo = require('../repository/oscarRepository');

async function gerarTokenUnico() {
  for (let i = 0; i < 101; i++) {
    const candidato = crypto.randomInt(0, 101);
    const existente = await repo.buscarPorToken(candidato);
    if (!existente) return candidato;
  }
  const err = new Error('Sem tokens disponíveis');
  err.status = 503;
  throw err;
}

async function logar(nomeEnviado, senhaEnviada) {
  if (!String(nomeEnviado || '').trim() || !String(senhaEnviada || '')) {
    const err = new Error('Login e senha são obrigatórios');
    err.status = 400;
    throw err;
  }

  const user = await repo.buscarUsuario(String(nomeEnviado || '').trim().toUpperCase());

  if (!user || user.senha !== String(senhaEnviada || '')) {
    const err = new Error('Login ou senha inválidos');
    err.status = 401;
    throw err;
  }

  const token = await gerarTokenUnico();
  await repo.salvarToken(user.nome, token);

  return {
    usuario: user.nome,
    token,
  };
}

async function logout(token) {
  if(token != null) {
    await repo.removerToken(token);
  }

  return;
}

async function validarToken(token) {
  const num = Number(token);
  const user = Number.isInteger(num) && num >= 0 && num <= 100
    ? await repo.buscarPorToken(num)
    : null;

  if (!user) {
    const err = new Error('Token inválido');
    err.status = 401;
    throw err;
  }
  return user;
}

module.exports = { logar, logout, validarToken };