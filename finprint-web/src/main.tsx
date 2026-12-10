import 'bootstrap/dist/css/bootstrap.min.css';
import './index.css';
import { StrictMode } from 'react';
import { createRoot } from 'react-dom/client';
import App from './App';

document.title = 'FinPrint — Credit Card & BNPL Debt Analysis';

createRoot(document.getElementById('root')!).render(<StrictMode><App /></StrictMode>);