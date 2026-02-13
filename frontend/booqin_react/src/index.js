import React from 'react';
import ReactDOM from 'react-dom/client';
import { createBrowserRouter, RouterProvider } from 'react-router-dom';
import './index.css';
import reportWebVitals from './reportWebVitals';
import axios from './axiosConfig';  // <--- Import the new config

import App from './App';
import AuthProvider from './components/AuthProvider';
import LoginPage from './pages/LoginPage';
import RegisterPage from './pages/RegisterPage';
import HomePage from './pages/HomePage';
import BookSearchPage from './pages/BookSearchPage';
import BookDetailPage from './pages/BookDetailPage';
import BasketPage from './pages/BasketPage';
import ProfilePage from './pages/ProfilePage';
import GenresPage from './pages/GenresPage';
import GenreSelectionPage from './pages/GenreSelectionPage';
import CreateBookPage from "./pages/CreateBookPage"; // or add if needed

ReactDOM.createRoot(document.getElementById('root')).render(<App />);

const router = createBrowserRouter([
  {
    path: '/',
    element: <App />,
    children: [
      { index: true, element: <HomePage /> },

      { path: 'login', element: <LoginPage /> },
      { path: 'register', element: <RegisterPage /> },
      { path: 'search', element: <BookSearchPage /> },
      { path: 'books/:isbn', element: <BookDetailPage /> },
      { path: 'basket', element: <BasketPage /> },
      { path: 'profile', element: <ProfilePage /> },
      { path: 'genres', element: <GenresPage /> },
      { path: 'genres/selection', element: <GenreSelectionPage /> },
      { path: '/add_book', element: <CreateBookPage />}
    ],
  },
]);

const root = ReactDOM.createRoot(document.getElementById('root'));
root.render(
  <React.StrictMode>
    <AuthProvider>
      <RouterProvider router={router} />
    </AuthProvider>
  </React.StrictMode>
);

reportWebVitals();
