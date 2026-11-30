const express = require('express');
const { logar } = require('../controllers/authController');

const router = express.Router();
router.post('/', logar);

module.exports = router;