const express = require('express');
const oscarRoutes = require('./routes/oscarRoutes');
const authRoutes = require('./routes/authRoutes');

const app = express();
app.use(express.json());

app.use('/auth', authRoutes);

app.use('/votar', oscarRoutes);

app.use((err, req, res, next) => {
  const status = err.status >= 400 && err.status < 600 ? err.status : 500;
  res.status(status).json({ erro: err.message || 'Erro interno' });
});

const port = 3001;
app.listen(port, '0.0.0.0', () => {
  console.log(`Server running on http://0.0.0.0:${port}`);
});