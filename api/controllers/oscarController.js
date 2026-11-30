const { votar: votarService } = require('../services/oscarService');

async function votar(req, res, next) {
  try {
    const { tipo, idEscolhido } = req.body;
    const votoSalvo = await votarService({
      nome: req.usuario.nome,
      tipo,
      idEscolhido,
    });
    return res.status(201).json(votoSalvo);
  } catch (err) {
    return next(err);
  }
}

module.exports = { votar };