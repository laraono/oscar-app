const authService = require('../services/authService');

async function logar(req, res, next) {
  try {
    const { nome, senha } = req.body || {};
    const resultado = await authService.logar(nome, senha);
    return res.status(200).json(resultado);
  } catch (err) {
    throw err;
  }
}

async function logout(req, res, next) {
    const token = req.headers.token
    try {
        await authService.logout(token)
        return res.status(200).json({ message: 'Logout efetuado com sucesso' });
    } catch (err) {
        return next(err);
    }
}

module.exports = { logar, logout };