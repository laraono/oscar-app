const { validarToken } = require('../services/authService');

async function validarLogin(req, res, next) {
  const token = req.headers.token

  if (!token) {
    return res.status(401).json({ erro: 'Token não informado' });
  }

  try {
    req.usuario = await validarToken(token);
    return next();
  } catch (err) {
    return res.status(401).json({ erro: 'Token inválido ou expirado' });
  }
}

module.exports = { validarLogin };