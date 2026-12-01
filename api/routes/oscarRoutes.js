const express = require('express');
const { validarLogin } = require('../middleware/middlewareAuth');
const { votar } = require('../controllers/oscarController');

const router = express.Router();
router.post('/', validarLogin, votar);

module.exports = router;