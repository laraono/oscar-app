const { verificarToken } = require('../services/authService');

function validarLogin(req, res, next) {
  const token = req.headers.token

  if (!token) {
    return res.status(401).json({ erro: 'Token não informado' });
  }

  try {
    req.usuario = verificarToken(token);
    return next();
  } catch (err) {
    return res.status(401).json({ erro: 'Token inválido ou expirado' });
  }
}

module.exports = { validarLogin };