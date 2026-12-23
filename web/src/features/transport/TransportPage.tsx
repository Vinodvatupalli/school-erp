import React from 'react';
import { useQuery } from '@tanstack/react-query';
import { Alert, Box, Card, CardContent, CircularProgress, Table, TableBody, TableCell, TableHead, TableRow } from '@mui/material';
import { api } from '../../api/client';
import { PageHeader } from '../../components/PageHeader';

interface Route {
  id: string;
  name: string;
  vehicleNo: string;
}

export const TransportPage: React.FC = () => {
  const { data, isLoading, error } = useQuery({
    queryKey: ['routes'],
    queryFn: () => api<Route[]>('/api/v1/routes'),
  });

  return (
    <Box>
      <PageHeader title="Transport" subtitle="Bus routes, vehicles, and live GPS tracking" />
      {isLoading && <CircularProgress />}
      {error && <Alert severity="error">{(error as Error).message}</Alert>}
      {data && (
        <Card>
          <CardContent>
            <Table>
              <TableHead>
                <TableRow>
                  <TableCell>Route Name</TableCell>
                  <TableCell>Vehicle No</TableCell>
                </TableRow>
              </TableHead>
              <TableBody>
                {data.map((r) => (
                  <TableRow key={r.id}>
                    <TableCell>{r.name}</TableCell>
                    <TableCell>{r.vehicleNo}</TableCell>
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
