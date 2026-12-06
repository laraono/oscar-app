const oscarService = require("../services/oscarService");

async function votar(req, res, next) {
  try {
    const dadosVoto = req.body || {};
    const nome = req.usuario?.nome;
    const resultado = await oscarService.votar({
      nome,
      usuarioInformado: dadosVoto.usuario,
      diretor: dadosVoto.diretorId,
      filme: dadosVoto.filmeId,
    });

    return res.status(200).json(resultado);
  } catch (err) {
    return next(err);
  }
}



async function consultarVoto(req, res, next) {
  try {
    const voto = await oscarService.consultarVoto(req.usuario?.nome);
    return res.status(200).json(voto);
  } catch (err) {
    return next(err);
  }
}

module.exports = { votar, consultarVoto };
