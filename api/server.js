require('dotenv').config();
const express = require('express');
const oscarRoutes = require('./routes/oscarRoutes');
const authRoutes = require('./routes/authRoutes');

const app = express();
app.use(express.json());

app.use('/logar', authRoutes);

app.use('/votar', oscarRoutes);

app.use((err, req, res, next) => {
  const status = err.status >= 400 && err.status < 600 ? err.status : 500;
  res.status(status).json({ erro: err.message || 'Erro interno' });
});

const port = process.env.PORT || 3000;
app.listen(port);