const authService = require('../services/authService');

async function logar(req, res, next) {
  try {
    const { nome, senha } = req.body || {};
    const resultado = await authService.logar(nome, senha);
    return res.status(200).json(resultado);
  } catch (err) {
    return next(err);
  }
}

async function logout(req, res, next) {
    const token = req.headers.token
    const resultado = await authService.logout(token);
}

module.exports = { logar, logout };