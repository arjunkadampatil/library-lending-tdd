import { render, screen } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import App from './App';

function jsonResponse(body, status = 200) {
  return Promise.resolve({
    ok: status < 400,
    status,
    json: () => Promise.resolve(body),
  });
}

const cleanCode = { id: 1, title: 'Clean Code', author: 'Robert C. Martin', available: true };

beforeEach(() => {
  global.fetch = vi.fn();
});

test('shows the books from the API', async () => {
  fetch.mockReturnValueOnce(jsonResponse([cleanCode]));

  render(<App />);

  expect(await screen.findByText('Clean Code')).toBeInTheDocument();
  expect(screen.getByText('Robert C. Martin')).toBeInTheDocument();
  expect(screen.getByText('Available')).toBeInTheDocument();
  expect(fetch).toHaveBeenCalledWith('/api/books');
});

test('adds a new book', async () => {
  const refactoring = { id: 2, title: 'Refactoring', author: 'Martin Fowler', available: true };
  fetch.mockReturnValueOnce(jsonResponse([])).mockReturnValueOnce(jsonResponse(refactoring, 201));
  const user = userEvent.setup();
  render(<App />);

  await user.type(screen.getByLabelText('Title'), 'Refactoring');
  await user.type(screen.getByLabelText('Author'), 'Martin Fowler');
  await user.click(screen.getByRole('button', { name: 'Add book' }));

  expect(await screen.findByText('Refactoring')).toBeInTheDocument();
  expect(fetch).toHaveBeenCalledWith('/api/books', {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify({ title: 'Refactoring', author: 'Martin Fowler' }),
  });
});

test('borrows an available book', async () => {
  fetch
    .mockReturnValueOnce(jsonResponse([cleanCode]))
    .mockReturnValueOnce(jsonResponse({ ...cleanCode, available: false }));
  const user = userEvent.setup();
  render(<App />);

  await user.click(await screen.findByRole('button', { name: 'Borrow' }));

  expect(await screen.findByText('Borrowed')).toBeInTheDocument();
  expect(screen.getByRole('button', { name: 'Return' })).toBeInTheDocument();
  expect(fetch).toHaveBeenCalledWith('/api/books/1/borrow', { method: 'POST' });
});

test('returns a borrowed book', async () => {
  fetch
    .mockReturnValueOnce(jsonResponse([{ ...cleanCode, available: false }]))
    .mockReturnValueOnce(jsonResponse(cleanCode));
  const user = userEvent.setup();
  render(<App />);

  await user.click(await screen.findByRole('button', { name: 'Return' }));

  expect(await screen.findByText('Available')).toBeInTheDocument();
  expect(fetch).toHaveBeenCalledWith('/api/books/1/return', { method: 'POST' });
});

test('shows the error message when the API rejects a request', async () => {
  fetch
    .mockReturnValueOnce(jsonResponse([cleanCode]))
    .mockReturnValueOnce(jsonResponse({ error: 'This book is already borrowed' }, 409));
  const user = userEvent.setup();
  render(<App />);

  await user.click(await screen.findByRole('button', { name: 'Borrow' }));

  expect(await screen.findByRole('alert')).toHaveTextContent('This book is already borrowed');
  expect(screen.getByText('Available')).toBeInTheDocument();
});
