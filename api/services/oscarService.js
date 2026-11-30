const { buscarVotoPorUsuarioETipo, criarVoto } = require('../repositories/oscarRepository');

const TIPOS_VALIDOS = ['filme', 'diretor'];

async function votar({ nome, tipo, idEscolhido }) {
  const tipoNormalizado = String(tipo || '').toLowerCase().trim();

  if (!TIPOS_VALIDOS.includes(tipoNormalizado)) {
    const err = new Error("Tipo inválido. Use 'filme' ou 'diretor'");
    err.status = 400;
    throw err;
  }

  if (!idEscolhido) {
    const err = new Error('idEscolhido é obrigatório');
    err.status = 400;
    throw err;
  }

  const jaVotou = await buscarVotoPorUsuarioETipo(nome, tipoNormalizado);
  if (jaVotou) {
    const err = new Error(`Usuário já votou na categoria ${tipoNormalizado}`);
    err.status = 409;
    throw err;
  }

  return criarVoto({
    nome,
    tipo: tipoNormalizado,
    idEscolhido: String(idEscolhido),
  });
}

module.exports = { votar };