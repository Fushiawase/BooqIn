import React, { useEffect, useState } from 'react';
import { Container, Card, Alert } from 'react-bootstrap';
import { useSessionContext } from '../components/AuthProvider';
import axios from 'axios';

const ProfilePage = () => {
  const { user } = useSessionContext();
  const [foundUser, setFoundUser] = useState(null);
  const [error, setError] = useState('');

  useEffect(() => {
    if (!user) {
      setError("Aucun utilisateur trouvé ou pas connecté.");
      return;
    }
    axios.get(`/api/v1/user/${user}`)
      .then(resp => setFoundUser(resp.data))
      .catch(() => setError("Aucun utilisateur trouvé."));
  }, [user]);

  if (error) {
    return (
      <Container className="py-5">
        <Alert variant="warning">{error}</Alert>
      </Container>
    );
  }

  if (!foundUser) return null; // or spinner

  return (
    <Container className="py-5">
      <Card className="shadow">
        <Card.Header className="text-center">
          <h2 className="mb-0">Profil Utilisateur</h2>
        </Card.Header>
        <Card.Body>
          <p><strong>Nom d'utilisateur:</strong> {foundUser.username}</p>
          <p><strong>Prénom:</strong> {foundUser.firstName}</p>
          <p><strong>Nom:</strong> {foundUser.lastName}</p>
          <p><strong>Email:</strong> {foundUser.email}</p>

          {foundUser.address && (
            <>
              <hr />
              <h5>Adresse</h5>
              <p><strong>Rue:</strong> {foundUser.address.streetName}</p>
              <p><strong>Numéro:</strong> {foundUser.address.streetNumber}</p>
              <p><strong>Ville:</strong> {foundUser.address.cityName}</p>
              <p><strong>Code postal:</strong> {foundUser.address.postCode}</p>
            </>
          )}
        </Card.Body>
      </Card>
      {user && (
        <Alert variant="info" className="text-center mt-4">
          Vous êtes connecté(e) en tant que <strong>{user}</strong>.
        </Alert>
      )}
    </Container>
  );
};

export default ProfilePage;
