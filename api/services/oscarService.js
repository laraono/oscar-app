const {
  buscarVoto,
  criarVoto,
} = require("../repository/oscarRepository");

const URL_OSCAR = "http://200.236.3.97/";
const TIPOS_VALIDOS = ["filme", "diretor"];

async function votar({ nome, tipo, idEscolhido }) {
  const tipoNormalizado = String(tipo || "").trim().toLowerCase();
  const idNormalizado = String(idEscolhido ?? "").trim();

  if (!nome || !TIPOS_VALIDOS.includes(tipoNormalizado) || !idNormalizado) {
    const err = new Error("Dados do voto inválidos");
    err.status = 400;
    throw err;
  }

  try {
    const jaVotou = await buscarVoto(nome, tipoNormalizado);
    if (jaVotou) {
      const err = new Error(`Usuário já votou na categoria ${tipoNormalizado}`);
      err.status = 409;
      throw err;
    }

    const existe = await checarSeExistePorTipoEId(idNormalizado, tipoNormalizado);

    if (!existe) {
      const err = new Error("Diretor/Filme não encontrado");
      err.status = 404;
      throw err;
    }


    const voto = await criarVoto(
      nome,
      idNormalizado,
      tipoNormalizado
    );

    return {
      sucesso: true,
      mensagem: "Voto confirmado com sucesso",
      voto,
    };
  } catch (err) {
    if (
      err.code === "SQLITE_CONSTRAINT_PRIMARYKEY" ||
      err.code === "SQLITE_CONSTRAINT"
    ) {
      const erroConflito = new Error("Usuário já confirmou o voto");
      erroConflito.status = 409;
      throw erroConflito;
    }
    throw err;
  }
}

async function checarSeExistePorTipoEId(idEscolhido, tipo) {
  const res = await fetch(`${URL_OSCAR}${tipo}.json`);
  if (!res.ok) {
    const err = new Error(`Ocorreu um erro ao checar id do ${tipo}`);
    err.status = 500;
    throw err;
  }

  const dados = await res.json();
  if (!Array.isArray(dados)) {
    return false;
  }

  return dados.some((item) => String(item.id) === String(idEscolhido));
}

module.exports = { votar };