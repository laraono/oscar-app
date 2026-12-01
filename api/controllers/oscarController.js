const oscarService = require("../services/oscarService");

async function votar(req, res, next) {
  try {
    const dadosVoto = req.dadosVoto || req.body?.dadosVoto || {};
    const nome = req.usuario?.nome;

    const resultado = await oscarService.votar({
      nome,
      tipo: dadosVoto.tipo,
      idEscolhido: dadosVoto.idEscolhido,
    });

    return res.status(200).json(resultado);
  } catch (err) {
    return next(err);
  }
}

module.exports = { votar };
