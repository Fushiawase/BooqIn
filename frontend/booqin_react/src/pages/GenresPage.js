import React, { useEffect, useState } from 'react';
import { Container, Row, Col, Card, Form, Button, Alert, ListGroup } from 'react-bootstrap';
import { useSessionContext } from '../components/AuthProvider';
import axios from 'axios';

const GenresPage = () => {
  const { user } = useSessionContext();
  const [allGenres, setAllGenres] = useState([]);
  const [userGenres, setUserGenres] = useState([]);
  const [addGenre, setAddGenre] = useState('');
  const [removeGenre, setRemoveGenre] = useState('');
  const [statusMsg, setStatusMsg] = useState('');

  useEffect(() => {
    // get all DB genres
    axios.get('/genres')
      .then(resp => setAllGenres(resp.data))
      .catch(() => setStatusMsg('Erreur lors de la récupération des genres.'));

    if (user) {
      fetchUserGenres();
    }
  }, [user]);

  const fetchUserGenres = () => {
    axios.get(`/api/v1/user/${user}`)
      .then(resp => {
        setUserGenres(resp.data.favoriteGenres || []);
      })
      .catch(() => setStatusMsg('Impossible de récupérer vos genres.'));
  };

  const handleAddGenre = async (e) => {
    e.preventDefault();
    setStatusMsg('');
    if (!user) {
      setStatusMsg('Vous devez être connecté pour ajouter un genre.');
      return;
    }
    try {
      const response = await axios.post(`/api/v1/user/${user}/genres`, { name: addGenre });
      if (response.status === 200) {
        setStatusMsg(`Genre ajouté : ${addGenre}`);
        fetchUserGenres();
      } else {
        setStatusMsg(`Erreur : code HTTP ${response.status}`);
      }
    } catch (err) {
      setStatusMsg("Erreur lors de l'ajout du genre (existe ?).");
    }
  };

  const handleRemoveGenre = async (e) => {
    e.preventDefault();
    setStatusMsg('');
    if (!user) {
      setStatusMsg('Vous devez être connecté pour retirer un genre.');
      return;
    }
    try {
      const response = await axios.delete(
        `/api/v1/user/${user}/genres/${encodeURIComponent(removeGenre)}`
      );
      if (response.status === 200) {
        setStatusMsg(`Genre retiré : ${removeGenre}`);
        fetchUserGenres();
      } else {
        setStatusMsg(`Erreur : code HTTP ${response.status}`);
      }
    } catch (err) {
      setStatusMsg('Erreur lors du retrait du genre (existe ?).');
    }
  };

  return (
    <Container className="py-4">
      <h1>Liste des Genres</h1>
      {statusMsg && <Alert variant="info">{statusMsg}</Alert>}

      <Row className="mb-4">
        <Col>
          <Card className="shadow-sm">
            <Card.Body>
              <Card.Title>Tous les genres disponibles</Card.Title>
              {allGenres.length > 0 ? (
                <ListGroup>
                  {allGenres.map(g => (
                    <ListGroup.Item key={g.name}>{g.name}</ListGroup.Item>
                  ))}
                </ListGroup>
              ) : (
                <p>Aucun genre trouvé.</p>
              )}
            </Card.Body>
          </Card>
        </Col>
      </Row>

      {user ? (
        <Row>
          <Col md={6}>
            <Card className="shadow-sm mb-4">
              <Card.Body>
                <Card.Title>Vos genres sélectionnés</Card.Title>
                {userGenres.length > 0 ? (
                  <ListGroup>
                    {userGenres.map(g => (
                      <ListGroup.Item key={g.name}>{g.name}</ListGroup.Item>
                    ))}
                  </ListGroup>
                ) : (
                  <p>Aucun genre sélectionné.</p>
                )}
              </Card.Body>
            </Card>
          </Col>

          <Col md={6}>
            <Card className="shadow-sm mb-4">
              <Card.Body>
                <Card.Title>Ajouter un genre favori</Card.Title>
                <Form onSubmit={handleAddGenre}>
                  <Form.Group className="mb-3">
                    <Form.Label>Nom du genre</Form.Label>
                    <Form.Control
                      type="text"
                      value={addGenre}
                      onChange={(e) => setAddGenre(e.target.value)}
                    />
                  </Form.Group>
                  <Button type="submit" variant="primary">Ajouter</Button>
                </Form>
              </Card.Body>
            </Card>

            <Card className="shadow-sm">
              <Card.Body>
                <Card.Title>Retirer un genre favori</Card.Title>
                <Form onSubmit={handleRemoveGenre}>
                  <Form.Group className="mb-3">
                    <Form.Label>Nom du genre</Form.Label>
                    <Form.Control
                      type="text"
                      value={removeGenre}
                      onChange={(e) => setRemoveGenre(e.target.value)}
                    />
                  </Form.Group>
                  <Button type="submit" variant="warning">Retirer</Button>
                </Form>
              </Card.Body>
            </Card>
          </Col>
        </Row>
      ) : (
        <Alert variant="warning">
          Vous n'êtes pas connecté. Connectez-vous pour gérer vos genres favoris.
        </Alert>
      )}
    </Container>
  );
};

export default GenresPage;
