import React from 'react';
import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query';
import { Alert, Box, Button, Card, CardContent, CircularProgress, Table, TableBody, TableCell, TableHead, TableRow } from '@mui/material';
import { api } from '../../api/client';
import { PageHeader } from '../../components/PageHeader';

interface Exam {
  id: string;
  name: string;
  maxMarks: number;
  published: boolean;
}

export const ExamsPage: React.FC = () => {
  const qc = useQueryClient();
  const { data, isLoading, error } = useQuery({
    queryKey: ['exams'],
    queryFn: () => api<Exam[]>('/api/v1/exams'),
  });

  const publish = useMutation({
    mutationFn: (id: string) => api(`/api/v1/exams/${id}/publish`, { method: 'POST' }),
    onSuccess: () => qc.invalidateQueries({ queryKey: ['exams'] }),
  });

  return (
    <Box>
      <PageHeader title="Exams & Report Cards" subtitle="Schedule exams, enter marks, and publish results" />
      {isLoading && <CircularProgress />}
      {error && <Alert severity="error">{(error as Error).message}</Alert>}
      {data && (
        <Card>
          <CardContent>
            <Table>
              <TableHead>
                <TableRow>
                  <TableCell>Exam</TableCell>
                  <TableCell>Max Marks</TableCell>
                  <TableCell>Published</TableCell>
                  <TableCell>Action</TableCell>
                </TableRow>
              </TableHead>
              <TableBody>
                {data.map((e) => (
                  <TableRow key={e.id}>
                    <TableCell>{e.name}</TableCell>
                    <TableCell>{e.maxMarks}</TableCell>
                    <TableCell>{e.published ? 'Yes' : 'Draft'}</TableCell>
                    <TableCell>
                      {!e.published && (
                        <Button size="small" variant="outlined" onClick={() => publish.mutate(e.id)}>
                          Publish Results
                        </Button>
                      )}
                    </TableCell>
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
