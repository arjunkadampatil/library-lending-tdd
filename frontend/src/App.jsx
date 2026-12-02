import { useEffect, useState } from 'react';

export default function App() {
  const [books, setBooks] = useState([]);
  const [title, setTitle] = useState('');
  const [author, setAuthor] = useState('');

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

  async function borrowBook(id) {
    const response = await fetch(`/api/books/${id}/borrow`, { method: 'POST' });
    const updated = await response.json();
    setBooks((current) => current.map((book) => (book.id === id ? updated : book)));
  }

  async function returnBook(id) {
    const response = await fetch(`/api/books/${id}/return`, { method: 'POST' });
    const updated = await response.json();
    setBooks((current) => current.map((book) => (book.id === id ? updated : book)));
  }

  return (
    <main>
      <h1>Library</h1>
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
              <button onClick={() => borrowBook(book.id)}>Borrow</button>
            ) : (
              <button onClick={() => returnBook(book.id)}>Return</button>
            )}
          </li>
        ))}
      </ul>
    </main>
  );
}
