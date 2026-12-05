const express = require('express');
const { validarLogin } = require('../middleware/middlewareAuth');
const { votar, consultarVoto } = require('../controllers/oscarController');

const router = express.Router();
router.post('/', validarLogin, votar);
router.get('/', validarLogin, consultarVoto);

module.exports = router;
