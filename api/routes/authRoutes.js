const express = require('express');
const { logar, logout } = require('../controllers/authController');

const router = express.Router();
router.post('/login', logar);
router.post('/logout', logout);

module.exports = router;