import React, { useState } from 'react';
import { Form, Button, Container, Alert } from 'react-bootstrap';
import { useNavigate } from 'react-router-dom';

function CreateBookPage() {

    function getCookieValue(name) {
        const match = document.cookie.match(new RegExp('(^| )' + name + '=([^;]+)'));
        return match ? match[2] : '';
    }

    const [formData, setFormData] = useState({
        isbn: '',
        name: '',
        authors: '',
        releaseDate: '',
        synopsis: '',
        imageUrl: ''
    });
    const [errorMessage, setErrorMessage] = useState('');
    const [successMessage, setSuccessMessage] = useState('');
    const navigate = useNavigate();


    const handleChange = (e) => {
        setFormData(prev => ({ ...prev, [e.target.name]: e.target.value }));
    };

    const handleSubmit = async (e) => {
        e.preventDefault();
        setErrorMessage('');
        setSuccessMessage('');

        const authorsArray = formData.authors
            .split(',')
            .map(author => author.trim())
            .filter(author => author.length > 0)
            .map(author => ({ fullname: author }));

        const payload = {
            isbn: formData.isbn,
            name: formData.name,
            authors: authorsArray,
            releaseDate: formData.releaseDate,
            synopsis: formData.synopsis,
            imageUrl: formData.imageUrl
        };

        try {
            const token = getCookieValue('XSRF-TOKEN');

            const response = await fetch('/api/v1/books/create', {
                method: 'POST',
                credentials: 'include',
                headers: {
                    'Content-Type': 'application/json',
                    'X-XSRF-TOKEN': token || ''
                },
                body: JSON.stringify(payload)
            });

            if (response.ok) {
                const createdBook = await response.json();
                setSuccessMessage(`Book "${createdBook.name}" created successfully!`);
            } else if (response.status === 400) {
                setErrorMessage('Invalid data or book already exists.');
            } else {
                setErrorMessage(`Server error: ${response.status}`);
            }
        } catch (err) {
            console.error('Error creating book:', err);
            setErrorMessage('Network or server error.');
        }
    };

    return (
        <Container className="py-5">
            <h2 className="mb-4">Create a New Book</h2>

            {successMessage && <Alert variant="success">{successMessage}</Alert>}
            {errorMessage && <Alert variant="danger">{errorMessage}</Alert>}

            <Form onSubmit={handleSubmit}>
                <Form.Group className="mb-3">
                    <Form.Label>ISBN</Form.Label>
                    <Form.Control
                        name="isbn"
                        value={formData.isbn}
                        onChange={handleChange}
                        required
                    />
                </Form.Group>

                <Form.Group className="mb-3">
                    <Form.Label>Name</Form.Label>
                    <Form.Control
                        name="name"
                        value={formData.name}
                        onChange={handleChange}
                        required
                    />
                </Form.Group>

                <Form.Group className="mb-3">
                    <Form.Label>Authors (comma separated)</Form.Label>
                    <Form.Control
                        name="authors"
                        value={formData.authors}
                        onChange={handleChange}
                        required
                    />
                    <Form.Text className="text-muted">
                        Enter author names separated by commas.
                    </Form.Text>
                </Form.Group>

                <Form.Group className="mb-3">
                    <Form.Label>Release Date (dd-MM-yyyy)</Form.Label>
                    <Form.Control
                        name="releaseDate"
                        value={formData.releaseDate}
                        onChange={handleChange}
                        placeholder="e.g. 26-06-1997"
                        required
                    />
                </Form.Group>

                <Form.Group className="mb-3">
                    <Form.Label>Synopsis</Form.Label>
                    <Form.Control
                        as="textarea"
                        rows={3}
                        name="synopsis"
                        value={formData.synopsis}
                        onChange={handleChange}
                    />
                </Form.Group>

                <Form.Group className="mb-3">
                    <Form.Label>Image URL</Form.Label>
                    <Form.Control
                        name="imageUrl"
                        value={formData.imageUrl}
                        onChange={handleChange}
                    />
                </Form.Group>

                <Button type="submit" variant="primary">
                    Create Book
                </Button>
            </Form>
        </Container>
    );
}

export default CreateBookPage;
