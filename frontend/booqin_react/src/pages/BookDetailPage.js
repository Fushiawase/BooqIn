import React, { useEffect, useState } from "react";
import { useParams } from "react-router-dom";
import axios from "axios";
import { Container, Card, Spinner, Alert } from "react-bootstrap";

const BookDetailPage = () => {
  const { isbn } = useParams();
  const [book, setBook] = useState(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");

  useEffect(() => {
    if (!isbn) {
      setError("No ISBN provided");
      setLoading(false);
      return;
    }
    axios
      .get(`/api/v1/books/${isbn}`)
      .then((resp) => {
        setBook(resp.data);
        setLoading(false);
      })
      .catch(() => {
        setError("Livre introuvable.");
        setLoading(false);
      });
  }, [isbn]);

  if (loading) {
    return <Spinner animation="border" className="d-block mx-auto mt-4" />;
  }
  if (error) {
    return <Alert variant="danger" className="mt-4 text-center">{error}</Alert>;
  }

  if (!book) {
    return null;
  }

  return (
    <Container className="mt-5">
      <Card className="shadow-lg">
        <Card.Body>
          <Card.Title className="text-center">{book.name}</Card.Title>
          <Card.Subtitle className="mb-3 text-muted text-center">ISBN: {book.isbn}</Card.Subtitle>

          {book.imageUrl && (
            <div className="text-center mb-3">
              <img
                src={book.imageUrl}
                alt={book.name}
                className="img-fluid"
                style={{ maxWidth: "300px" }}
              />
            </div>
          )}

          {book.authors && book.authors.length > 0 && (
            <Card.Text>
              <strong>Auteur(s) :</strong>{" "}
              {book.authors.map((a) => a.fullname || (a.firstName + " " + a.lastName)).join(", ")}
            </Card.Text>
          )}

          <Card.Text>
            <strong>Date de publication :</strong> {book.releaseDate}
          </Card.Text>

          {book.synopsis && (
            <>
              <Card.Text><strong>Synopsis :</strong></Card.Text>
              <Card.Text className="fst-italic">{book.synopsis}</Card.Text>
            </>
          )}
        </Card.Body>
      </Card>
    </Container>
  );
};

export default BookDetailPage;
