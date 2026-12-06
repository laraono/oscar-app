const {
  buscarVoto,
  criarVoto
} = require("../repository/oscarRepository");

const URL_OSCAR = "http://200.236.3.97/";

async function votar({ nome, usuarioInformado, diretor, filme }) {

  if (!nome || !usuarioInformado || !diretor || !filme) {
    const err = new Error("Dados do voto inválidos");
    err.status = 400;
    throw err;
  }

  if (String(usuarioInformado).trim().toUpperCase() !== nome) {
    const err = new Error("Token não pertence a este usuário");
    err.status = 401;
    throw err;
  }

  try {
    const jaVotou = await buscarVoto(nome);
    if (jaVotou) {
      const err = new Error(`Usuário já votou`);
      err.status = 409;
      throw err;
    }

    const existeFilme = await checarSeExiste(filme, "filme");
    const existeDiretor = await checarSeExiste(diretor, "diretor");


    if (!existeFilme || !existeDiretor) {
      const err = new Error("Diretor/Filme não encontrado");
      err.status = 404;
      throw err;
    }

    const voto = await criarVoto(
      nome,
      diretor, 
      filme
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

async function consultarVoto(nome) {
  if (!nome) {
    const err = new Error("Usuário inválido");
    err.status = 400;
    throw err;
  }

  const voto = await buscarVoto(nome);
  if (!voto) {
    const err = new Error("Usuário ainda não votou");
    err.status = 404;
    throw err;
  }

  const [filmes, diretores] = await Promise.all([
    buscarLista("filme"),
    buscarLista("diretor"),
  ]);

  const filme = filmes.find((f) => String(f.id) === String(voto.filme));
  const diretor = diretores.find((d) => String(d.id) === String(voto.diretor));

  return {
    nome: voto.nome,
    filme: {
      id: voto.filme,
      nome: filme?.nome ?? null,
    },
    diretor: {
      id: voto.diretor,
      nome: diretor?.nome ?? null,
    },
  };
}

async function buscarLista(tipo) {
  const res = await fetch(`${URL_OSCAR}${tipo}.json`);
  if (!res.ok) {
    const err = new Error(`Ocorreu um erro ao buscar ${tipo}`);
    err.status = 500;
    throw err;
  }

  const dados = await res.json();
  return Array.isArray(dados) ? dados : [];
}

async function checarSeExiste(idEscolhido, tipo) {
  const dados = await buscarLista(tipo);
  return dados.some((item) => String(item.id) === String(idEscolhido));
}

module.exports = { votar, consultarVoto };
