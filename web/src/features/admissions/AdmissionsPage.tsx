import React from 'react';
import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query';
import { Alert, Box, Button, Card, CardContent, CircularProgress, Table, TableBody, TableCell, TableHead, TableRow } from '@mui/material';
import { api } from '../../api/client';
import { PageHeader } from '../../components/PageHeader';

interface Application {
  id: string;
  firstName: string;
  lastName?: string;
  grade: string;
  guardianName: string;
  status: string;
}

export const AdmissionsPage: React.FC = () => {
  const qc = useQueryClient();
  const { data, isLoading, error } = useQuery({
    queryKey: ['applications'],
    queryFn: () => api<Application[]>('/api/v1/applications'),
  });

  const approve = useMutation({
    mutationFn: (id: string) => api(`/api/v1/applications/${id}/approve`, { method: 'POST' }),
    onSuccess: () => qc.invalidateQueries({ queryKey: ['applications'] }),
  });

  return (
    <Box>
      <PageHeader title="Admissions" subtitle="Enquiries, applications, and approval workflow" />
      {isLoading && <CircularProgress />}
      {error && <Alert severity="error">{(error as Error).message}</Alert>}
      {data && (
        <Card>
          <CardContent>
            <Table>
              <TableHead>
                <TableRow>
                  <TableCell>Applicant</TableCell>
                  <TableCell>Grade</TableCell>
                  <TableCell>Guardian</TableCell>
                  <TableCell>Status</TableCell>
                  <TableCell>Action</TableCell>
                </TableRow>
              </TableHead>
              <TableBody>
                {data.map((a) => (
                  <TableRow key={a.id}>
                    <TableCell>{`${a.firstName} ${a.lastName ?? ''}`.trim()}</TableCell>
                    <TableCell>{a.grade}</TableCell>
                    <TableCell>{a.guardianName}</TableCell>
                    <TableCell>{a.status}</TableCell>
                    <TableCell>
                      {a.status !== 'APPROVED' && (
                        <Button size="small" variant="outlined" onClick={() => approve.mutate(a.id)}>
                          Approve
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
