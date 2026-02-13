import React from "react";
import { Navbar, Nav, Container, NavDropdown } from "react-bootstrap";
import { NavLink, useNavigate } from "react-router-dom";
import { useSessionContext } from "./AuthProvider";

const BooqInNavbar = () => {
  const { user, logout } = useSessionContext();
  const navigate = useNavigate();

  const handleLogout = () => {
    logout();
    navigate("/login");
  };

  // If user is actually the string "null", treat that as not logged in.
  // If it's truly null/undefined or empty string, same logic.
  const isLoggedIn = user && user !== "null";

  return (
    <Navbar expand="lg" bg="light" className="shadow-sm">
      <Container>
        <Navbar.Brand as={NavLink} to="/">Booqin</Navbar.Brand>
        <Navbar.Toggle aria-controls="main-nav" />
        <Navbar.Collapse id="main-nav">
          {/* Left side links */}
          <Nav className="me-auto">
            <Nav.Link as={NavLink} to="/search">Recherche</Nav.Link>
            <Nav.Link as={NavLink} to="/basket">Panier</Nav.Link>
            <Nav.Link as={NavLink} to="/add_book">Ajouter un livre</Nav.Link>
          </Nav>

          {/* Right side links */}
          <Nav>
            {isLoggedIn ? (
              /* We have a real user -> Show dropdown with user name */
              <NavDropdown title={user} id="userDropdown">
                <NavDropdown.Item as={NavLink} to="/profile">
                  Mon Profil
                </NavDropdown.Item>
                <NavDropdown.Item as={NavLink} to="/genres">
                  Genres
                </NavDropdown.Item>
                <NavDropdown.Divider />
                <NavDropdown.Item onClick={handleLogout}>
                  Déconnexion
                </NavDropdown.Item>
              </NavDropdown>
            ) : (
              /* No user -> show Connexion + S'inscrire links */
              <>
                <Nav.Link as={NavLink} to="/login">Connexion</Nav.Link>
                <Nav.Link as={NavLink} to="/register">S'inscrire</Nav.Link>
              </>
            )}
          </Nav>
        </Navbar.Collapse>
      </Container>
    </Navbar>
  );
};

export default BooqInNavbar;
