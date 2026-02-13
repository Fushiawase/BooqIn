import React from 'react';
import { Link } from 'react-router-dom';
import { useSessionContext } from '../components/AuthProvider';
import { Container, Row, Col, Card } from 'react-bootstrap';
// If you want the navbar only on the home page, import it here:
// import BooqInNavbar from '../components/BooqInNavbar';

const HomePage = () => {
  const { user } = useSessionContext();

  return (
    <>
      {/* If you want the navbar only on this page:
          <BooqInNavbar />
      */}

      {/* Hero Section */}
      <div className="bg-light py-5 mb-5">
        <div className="container text-center">
          <h1 className="display-4">Bienvenue sur Booqin</h1>
          <Link to="/search" className="btn btn-primary btn-lg mt-3">
            Rechercher un livre
          </Link>
        </div>
      </div>

      {/* Main Content: Cards */}
      <Container>
        <Row className="g-4">
          {/* If user is not logged in, show an “Inscription” card */}
          {!user && (
            <Col md={6} lg={4}>
              <Card className="shadow-sm">
                <Card.Body className="text-center">
                  <Card.Title>Inscription</Card.Title>
                  <Card.Text>
                    Créez un compte et rejoignez la communauté.
                  </Card.Text>
                  <Link to="/register" className="btn btn-primary">
                    S'inscrire
                  </Link>
                </Card.Body>
              </Card>
            </Col>
          )}

          {/* Profil Utilisateur */}
          <Col md={6} lg={4}>
            <Card className="shadow-sm">
              <Card.Body className="text-center">
                <Card.Title>Profil Utilisateur</Card.Title>
                <Card.Text>
                  Consultez ou modifiez vos informations personnelles.
                </Card.Text>
                <Link to="/profile" className="btn btn-primary">
                  Voir le profil
                </Link>
              </Card.Body>
            </Card>
          </Col>

          {/* Sélection de Genres */}
          <Col md={6} lg={4}>
            <Card className="shadow-sm">
              <Card.Body className="text-center">
                <Card.Title>Sélection de Genres</Card.Title>
                <Card.Text>
                  Ajoutez ou supprimez des genres à votre liste.
                </Card.Text>
                <Link to="/genres/selection" className="btn btn-primary">
                  Gérer mes genres
                </Link>
              </Card.Body>
            </Card>
          </Col>

          {/* Liste des Genres */}
          <Col md={6} lg={4}>
            <Card className="shadow-sm">
              <Card.Body className="text-center">
                <Card.Title>Liste des Genres</Card.Title>
                <Card.Text>
                  Consultez tous les genres disponibles et vos genres sélectionnés.
                </Card.Text>
                <Link to="/genres" className="btn btn-primary">
                  Voir les genres
                </Link>
              </Card.Body>
            </Card>
          </Col>
        </Row>
      </Container>
    </>
  );
};

export default HomePage;
