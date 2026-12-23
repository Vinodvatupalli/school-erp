import React from 'react';
import { useQuery } from '@tanstack/react-query';
import { Alert, Box, Card, CardContent, CircularProgress, Table, TableBody, TableCell, TableHead, TableRow } from '@mui/material';
import { api } from '../../api/client';
import { PageHeader } from '../../components/PageHeader';

interface Book {
  id: string;
  isbn: string;
  title: string;
  author?: string;
  availableCopies: number;
}

export const LibraryPage: React.FC = () => {
  const { data, isLoading, error } = useQuery({
    queryKey: ['books'],
    queryFn: () => api<Book[]>('/api/v1/books'),
  });

  return (
    <Box>
      <PageHeader title="Library" subtitle="Catalogue, issue, return, and overdue fines" />
      {isLoading && <CircularProgress />}
      {error && <Alert severity="error">{(error as Error).message}</Alert>}
      {data && (
        <Card>
          <CardContent>
            <Table>
              <TableHead>
                <TableRow>
                  <TableCell>ISBN</TableCell>
                  <TableCell>Title</TableCell>
                  <TableCell>Author</TableCell>
                  <TableCell>Available</TableCell>
                </TableRow>
              </TableHead>
              <TableBody>
                {data.map((b) => (
                  <TableRow key={b.id}>
                    <TableCell>{b.isbn}</TableCell>
                    <TableCell>{b.title}</TableCell>
                    <TableCell>{b.author || '—'}</TableCell>
                    <TableCell>{b.availableCopies}</TableCell>
                  </TableRow>
                ))}
              </TableBody>
            </Table>
          </CardContent>
        </Card>
      )}
    </Box>
  );
};
