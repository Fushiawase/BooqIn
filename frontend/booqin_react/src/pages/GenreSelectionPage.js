import React from 'react';
import { useLocation, useNavigate } from 'react-router-dom';
import { Container, Card, Alert, Button } from 'react-bootstrap';

/**
 * A page that displays:
 * - a success message if a genre was added,
 * - a warning if a genre was removed,
 * - or a neutral message if neither happened.
 *
 * You can pass data via `location.state` or query params.
 */
const GenreSelectionPage = () => {
  const location = useLocation();
  const navigate = useNavigate();

  // 1) Check location.state first
  const addedGenreState = location.state?.addedGenre || null;
  const removedGenreState = location.state?.removedGenre || null;

  // 2) Optionally parse URL query params if you prefer that approach:
  const searchParams = new URLSearchParams(location.search);
  const addedGenreQuery = searchParams.get('addedGenre');
  const removedGenreQuery = searchParams.get('removedGenre');

  // 3) Decide which values to display:
  const addedGenre = addedGenreState || addedGenreQuery;
  const removedGenre = removedGenreState || removedGenreQuery;

  // 4) Build the UI logic:
  let alertContent = (
    <Alert variant="secondary">
      No changes were made.
    </Alert>
  );
  if (addedGenre) {
    alertContent = (
      <Alert variant="success">
        <strong>Successfully added:</strong> {addedGenre}
      </Alert>
    );
  } else if (removedGenre) {
    alertContent = (
      <Alert variant="warning">
        <strong>Successfully removed:</strong> {removedGenre}
      </Alert>
    );
  }

  return (
    <Container className="py-5">
      <div className="row justify-content-center">
        <div className="col-md-8 col-lg-6">
          <Card className="shadow">
            <Card.Header className="text-center">
              <h1 className="h4 mb-0">User Genre Selection</h1>
            </Card.Header>
            <Card.Body>
              {alertContent}

              <hr className="my-4"/>

              <div className="text-center">
                <Button variant="primary" onClick={() => navigate('/genres')}>
                  Back to Genres List
                </Button>
              </div>
            </Card.Body>
          </Card>
        </div>
      </div>
    </Container>
  );
};

export default GenreSelectionPage;
