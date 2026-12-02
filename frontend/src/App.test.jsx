import { render, screen } from '@testing-library/react';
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
