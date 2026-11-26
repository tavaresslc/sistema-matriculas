import React from 'react';
import { createRoot } from 'react-dom/client';
import App from './App.jsx';
import { SessaoProvider } from './sessao.jsx';
import './styles.css';

createRoot(document.getElementById('root')).render(
  <React.StrictMode>
    <SessaoProvider>
      <App />
    </SessaoProvider>
  </React.StrictMode>,
);
