import React, { useEffect, useState } from 'react';
import { Container, Alert, Card, Button, Row, Col } from 'react-bootstrap';
import { useSessionContext } from '../components/AuthProvider';
import { useNavigate } from 'react-router-dom';
import axios from 'axios';

const BasketPage = () => {
  const { user } = useSessionContext();
  const navigate = useNavigate();
  const [foundBasket, setFoundBasket] = useState(null);
  const [error, setError] = useState('');

  useEffect(() => {
    if (!user) {
      setError("Vous n'êtes pas connecté.");
      return;
    }
    // Example endpoint: GET /api/v1/user/{username}/basket
    axios.get(`/api/v1/user/${user}/basket`)
      .then(resp => {
        setFoundBasket(resp.data); // shape: { id, content: [ {book:..., owner:...}, ... ] }
      })
      .catch(() => setFoundBasket(null));
  }, [user]);

  const handleRemove = async (bookInstanceId) => {
    try {
      await axios.delete(`/api/v1/user/${user}/basket/items/${bookInstanceId}`);
      // Remove item from local state
      setFoundBasket(old => {
        if (!old) return null;
        return {
          ...old,
          content: old.content.filter(bi => bi.id !== bookInstanceId)
        };
      });
    } catch (err) {
      setError("Erreur lors de la suppression de l'élément du panier.");
    }
  };

  if (!user) {
    return (
      <Container className="py-4">
        <Alert variant="warning" className="fs-5">
          {error}
          <br />
          <a href="/login" className="alert-link">
            Connectez-vous
          </a>{" "}
          pour accéder à votre panier.
        </Alert>
      </Container>
    );
  }

  return (
    <Container className="py-4">
      <h1>Mon Panier</h1>
      {error && <Alert variant="danger">{error}</Alert>}

      {!foundBasket && (
        <Alert variant="info">
          Votre panier est introuvable.
        </Alert>
      )}

      {foundBasket && (
        <>
          {(!foundBasket.content || foundBasket.content.length === 0) && (
            <Alert variant="info">
              <strong>Panier vide :</strong> Vous n'avez aucun livre dans votre panier.
              <br/>
              <Button variant="primary" className="mt-2" onClick={() => navigate('/search')}>
                Rechercher un livre
              </Button>
            </Alert>
          )}

          {foundBasket.content && foundBasket.content.length > 0 && (
            <>
              <h2 className="mb-4">Contenu de votre panier</h2>
              <Row className="g-3">
                {foundBasket.content.map((bookInstance) => (
                  <Col xs={12} key={bookInstance.id}>
                    <Card className="shadow-sm">
                      <Card.Body>
                        <Card.Title>{bookInstance.book.name}</Card.Title>
                        <Card.Text>
                          Propriétaire : {bookInstance.owner.username}
                        </Card.Text>
                        <Button
                          variant="danger"
                          onClick={() => handleRemove(bookInstance.id)}
                        >
                          Supprimer du panier
                        </Button>
                      </Card.Body>
                    </Card>
                  </Col>
                ))}
              </Row>
            </>
          )}
        </>
      )}
    </Container>
  );
};

export default BasketPage;
