const authService = require('../service/authService');

async function logar(req, res){
    const { nome, senha } = req.body;
    authService.logar(nome, senha);
    return res.status(200).json({});

}
module.exports = { logar };