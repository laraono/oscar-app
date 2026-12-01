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

module.exports = { logar };