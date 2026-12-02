import { useEffect, useState } from 'react';

export default function App() {
  const [books, setBooks] = useState([]);

  useEffect(() => {
    fetch('/api/books')
      .then((response) => response.json())
      .then(setBooks);
  }, []);

  return (
    <main>
      <h1>Library</h1>
      <ul>
        {books.map((book) => (
          <li key={book.id}>
            <strong>{book.title}</strong> <span>{book.author}</span>{' '}
            <span>{book.available ? 'Available' : 'Borrowed'}</span>
          </li>
        ))}
      </ul>
    </main>
  );
}
