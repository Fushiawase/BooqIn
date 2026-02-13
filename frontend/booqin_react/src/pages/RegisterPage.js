import React, { useState } from 'react';
import { Form, Button, Container, Alert } from 'react-bootstrap';

// Helper function: parse the "document.cookie" string for a given cookie name
function getCookieValue(name) {
  const match = document.cookie.match(new RegExp('(^| )' + name + '=([^;]+)'));
  return match ? match[2] : '';
}

function RegisterPage() {
  const [formData, setFormData] = useState({
    username: '',
    firstName: '',
    lastName: '',
    email: '',
    streetName: '',
    streetNumber: '',
    cityName: '',
    postCode: '',
    password: ''
  });

  const [errorMessage, setErrorMessage] = useState('');
  const [successUser, setSuccessUser] = useState('');

  // Update form data as user types
  const handleChange = (e) => {
    setFormData((prev) => ({ ...prev, [e.target.name]: e.target.value }));
  };

  // When the user submits
  const handleSubmit = async (e) => {
    e.preventDefault();
    setErrorMessage('');
    setSuccessUser('');

    const userData = {
      username: formData.username,
      firstName: formData.firstName,
      lastName: formData.lastName,
      email: formData.email,
      password: formData.password,
      address: {
        streetName: formData.streetName,
        streetNumber: formData.streetNumber,
        cityName: formData.cityName,
        postCode: formData.postCode
      }
    };

    try {
      // Grab the XSRF token from the cookie named 'XSRF-TOKEN'
      const token = getCookieValue('XSRF-TOKEN');

      // Make the POST request with credentials/cookies and the CSRF header
      const response = await fetch('/api/v1/register', {
        method: 'POST',
        credentials: 'include',
        headers: {
          'Content-Type': 'application/json',
          'X-XSRF-TOKEN': token
        },
        body: JSON.stringify(userData)
      });

      if (response.ok) {
        // Success => parse JSON to get the created user
        const createdUser = await response.json();
        setSuccessUser(createdUser.username);
      } else if (response.status === 400) {
        // Usually means user already exists or invalid data
        setErrorMessage('Enregistrement impossible (utilisateur existant ou données invalides).');
      } else {
        // Some other server error
        setErrorMessage(`Erreur serveur: ${response.status}`);
      }
    } catch (err) {
      console.error('Network or server error:', err);
      setErrorMessage('Erreur réseau ou serveur pendant l\'enregistrement.');
    }
  };

  return (
    <Container className="py-5">
      <h2 className="mb-4">Inscription</h2>

      {/* Success Alert */}
      {successUser && (
        <Alert variant="success">
          <strong>Bienvenue sur Booqin, </strong> {successUser} !
        </Alert>
      )}

      {/* Error Alert */}
      {errorMessage && <Alert variant="danger">{errorMessage}</Alert>}

      <Form onSubmit={handleSubmit}>
        {/* Username */}
        <Form.Group className="mb-3">
          <Form.Label>Nom d'utilisateur</Form.Label>
          <Form.Control
            name="username"
            value={formData.username}
            onChange={handleChange}
            required
          />
        </Form.Group>

        {/* First Name */}
        <Form.Group className="mb-3">
          <Form.Label>Prénom</Form.Label>
          <Form.Control
            name="firstName"
            value={formData.firstName}
            onChange={handleChange}
            required
          />
        </Form.Group>

        {/* Last Name */}
        <Form.Group className="mb-3">
          <Form.Label>Nom</Form.Label>
          <Form.Control
            name="lastName"
            value={formData.lastName}
            onChange={handleChange}
            required
          />
        </Form.Group>

        {/* Email */}
        <Form.Group className="mb-3">
          <Form.Label>Email</Form.Label>
          <Form.Control
            type="email"
            name="email"
            value={formData.email}
            onChange={handleChange}
            required
          />
        </Form.Group>

        <hr />
        <h5>Adresse</h5>

        {/* Street Name */}
        <Form.Group className="mb-3">
          <Form.Label>Rue</Form.Label>
          <Form.Control
            name="streetName"
            value={formData.streetName}
            onChange={handleChange}
          />
        </Form.Group>

        {/* Street Number */}
        <Form.Group className="mb-3">
          <Form.Label>Numéro</Form.Label>
          <Form.Control
            type="number"
            name="streetNumber"
            value={formData.streetNumber}
            onChange={handleChange}
          />
        </Form.Group>

        {/* City Name */}
        <Form.Group className="mb-3">
          <Form.Label>Ville</Form.Label>
          <Form.Control
            name="cityName"
            value={formData.cityName}
            onChange={handleChange}
          />
        </Form.Group>

        {/* Post Code */}
        <Form.Group className="mb-3">
          <Form.Label>Code postal</Form.Label>
          <Form.Control
            type="number"
            name="postCode"
            value={formData.postCode}
            onChange={handleChange}
          />
        </Form.Group>

        {/* Password */}
        <Form.Group className="mb-3">
          <Form.Label>Mot de passe</Form.Label>
          <Form.Control
            type="password"
            name="password"
            value={formData.password}
            onChange={handleChange}
            required
          />
        </Form.Group>

        <Button type="submit" variant="primary">
          S'inscrire
        </Button>
      </Form>
    </Container>
  );
}

export default RegisterPage;
