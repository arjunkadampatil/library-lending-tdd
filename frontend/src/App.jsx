import { useEffect, useState } from 'react';

export default function App() {
  const [books, setBooks] = useState([]);
  const [title, setTitle] = useState('');
  const [author, setAuthor] = useState('');
  const [error, setError] = useState('');

  useEffect(() => {
    fetch('/api/books')
      .then((response) => response.json())
      .then(setBooks);
  }, []);

  async function addBook(event) {
    event.preventDefault();
    const response = await fetch('/api/books', {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ title, author }),
    });
    const created = await response.json();
    setBooks((current) => [...current, created]);
    setTitle('');
    setAuthor('');
  }

  async function changeLoan(id, action) {
    const response = await fetch(`/api/books/${id}/${action}`, { method: 'POST' });
    const body = await response.json();
    if (!response.ok) {
      setError(body.error);
      return;
    }
    setError('');
    setBooks((current) => current.map((book) => (book.id === id ? body : book)));
  }

  return (
    <main>
      <h1>Library</h1>
      {error && <p role="alert">{error}</p>}
      <form onSubmit={addBook}>
        <label>
          Title
          <input value={title} onChange={(e) => setTitle(e.target.value)} />
        </label>
        <label>
          Author
          <input value={author} onChange={(e) => setAuthor(e.target.value)} />
        </label>
        <button type="submit">Add book</button>
      </form>
      <ul>
        {books.map((book) => (
          <li key={book.id}>
            <strong>{book.title}</strong> <span>{book.author}</span>{' '}
            <span>{book.available ? 'Available' : 'Borrowed'}</span>{' '}
            {book.available ? (
              <button onClick={() => changeLoan(book.id, 'borrow')}>Borrow</button>
            ) : (
              <button onClick={() => changeLoan(book.id, 'return')}>Return</button>
            )}
          </li>
        ))}
      </ul>
    </main>
  );
}
