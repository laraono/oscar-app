const express = require('express');
const { validarLogin } = require('../middlewares/middlewareAuth');
const { votar } = require('../controllers/oscarController');

const router = express.Router();
router.post('/', validarLogin, votar);

module.exports = router;