import React from 'react';
import BooqInNavbar from './components/BooqInNavbar';
import { Outlet } from 'react-router-dom';

const App = () => {
  return (
    <>
      <BooqInNavbar />
      <Outlet />
    </>
  );
};

export default App;
