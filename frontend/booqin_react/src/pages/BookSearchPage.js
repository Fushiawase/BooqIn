import React, { useState, useEffect } from "react";
import axios from "axios";
import { Container, Form, Button, ListGroup, Spinner, Alert, Row, Col } from "react-bootstrap";
import { Link } from "react-router-dom";

const BookSearchPage = () => {
  const [title, setTitle] = useState("");
  const [author, setAuthor] = useState("");
  const [dateMin, setDateMin] = useState("");
  const [dateMax, setDateMax] = useState("");
  const [books, setBooks] = useState([]);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState("");
  const [page, setPage] = useState(0);
  const [totalPages, setTotalPages] = useState(1);
  const [size, setSize] = useState(10);

  const fetchBooks = async () => {
    try {
      setLoading(true);
      setError("");
      const params = new URLSearchParams();
      if (title) params.append("title", title);
      if (author) params.append("author", author);
      if (dateMin) params.append("dateMin", dateMin);
      if (dateMax) params.append("dateMax", dateMax);
      params.append("page", page);
      params.append("size", size);

      const resp = await axios.get(`/api/v1/books/search?${params.toString()}`);
      if (resp.status === 204) {
        setBooks([]);
        setError("Aucun livre trouvé.");
        setLoading(false);
        return;
      }
      const data = resp.data;
      setBooks(data.content);
      setTotalPages(data.totalPages);
      setLoading(false);
    } catch (err) {
      setLoading(false);
      setError("Erreur lors de la recherche.");
    }
  };

  useEffect(() => {
    fetchBooks();
    // eslint-disable-next-line
  }, [page, size]);

  const handleSubmit = (e) => {
    e.preventDefault();
    setPage(0); // Reset to first page
    fetchBooks();
  };

  return (
    <Container className="mt-5">
      <h1>Recherche de Livres</h1>
      <Form onSubmit={handleSubmit} className="row g-3">
        <Col md={3}>
          <Form.Control
            type="text"
            placeholder="Titre..."
            value={title}
            onChange={(e) => setTitle(e.target.value)}
          />
        </Col>
        <Col md={3}>
          <Form.Control
            type="text"
            placeholder="Auteur..."
            value={author}
            onChange={(e) => setAuthor(e.target.value)}
          />
        </Col>
        <Col md={3}>
          <Form.Control
            type="date"
            value={dateMin}
            onChange={(e) => setDateMin(e.target.value)}
          />
        </Col>
        <Col md={3}>
          <Form.Control
            type="date"
            value={dateMax}
            onChange={(e) => setDateMax(e.target.value)}
          />
        </Col>
        <Col xs={12}>
          <Button type="submit" className="w-100 btn btn-primary">
            Rechercher
          </Button>
        </Col>
      </Form>

      <h2 className="mt-4">📚 Résultats</h2>
      {loading && <Spinner animation="border" className="d-block mx-auto mt-4" />}
      {error && <Alert variant="danger" className="mt-4">{error}</Alert>}

      {books && books.length > 0 && (
        <ListGroup className="mt-3">
          {books.map((book) => (
            <ListGroup.Item
              key={book.isbn}
              className="d-flex justify-content-between align-items-center"
            >
              <Link to={`/books/${book.isbn}`} className="text-decoration-none">
                {book.name}
              </Link>

              {/* "new instance" button example */}
              <Button
                variant="secondary"
                onClick={() => {
                  alert("TODO: 'new instance' endpoint not provided.");
                }}
              >
                new instance
              </Button>

              {/* "Add to basket" button example */}
              <Button
                variant="secondary"
                onClick={async () => {
                  alert("TODO: implement basket add logic here.");
                }}
              >
                basket
              </Button>
            </ListGroup.Item>
          ))}
        </ListGroup>
      )}

      {/* PAGINATION */}
      {books.length > 0 && (
        <div className="mt-4 text-center">
          <Button
            onClick={() => setPage(page - 1)}
            disabled={page === 0}
            className="m-2"
          >
            ← Précédent
          </Button>
          <span>Page {page + 1} sur {totalPages}</span>
          <Button
            onClick={() => setPage(page + 1)}
            disabled={page + 1 >= totalPages}
            className="m-2"
          >
            Suivant →
          </Button>
          <Form.Select
            value={size}
            onChange={(e) => {
              setSize(parseInt(e.target.value));
              setPage(0);
            }}
            className="mt-2 d-inline-block"
            style={{ width: "auto" }}
          >
            <option value="5">5 livres par page</option>
            <option value="10">10 livres par page</option>
            <option value="20">20 livres par page</option>
          </Form.Select>
        </div>
      )}
    </Container>
  );
};

export default BookSearchPage;
