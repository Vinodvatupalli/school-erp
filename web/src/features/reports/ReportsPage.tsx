import React from 'react';
import { useQuery } from '@tanstack/react-query';
import { Alert, Box, Card, CardContent, CircularProgress, Table, TableBody, TableCell, TableHead, TableRow } from '@mui/material';
import { api } from '../../api/client';
import { PageHeader } from '../../components/PageHeader';

interface FeeDue {
  invoiceId: string;
  studentId: string;
  netAmount: number;
  status: string;
}

export const ReportsPage: React.FC = () => {
  const { data, isLoading, error } = useQuery({
    queryKey: ['fee-dues'],
    queryFn: () => api<FeeDue[]>('/api/v1/reports/fee-dues'),
  });

  return (
    <Box>
      <PageHeader title="Reports & Dashboards" subtitle="Event-sourced fee dues, attendance, and academic summaries" />
      {isLoading && <CircularProgress />}
      {error && <Alert severity="error">{(error as Error).message}</Alert>}
      {data && (
        <Card>
          <CardContent>
            <Table>
              <TableHead>
                <TableRow>
                  <TableCell>Invoice ID</TableCell>
                  <TableCell>Student ID</TableCell>
                  <TableCell>Amount Due</TableCell>
                  <TableCell>Status</TableCell>
                </TableRow>
              </TableHead>
              <TableBody>
                {data.map((d) => (
                  <TableRow key={d.invoiceId}>
                    <TableCell>{d.invoiceId}</TableCell>
                    <TableCell>{d.studentId}</TableCell>
                    <TableCell>{d.netAmount}</TableCell>
                    <TableCell>{d.status}</TableCell>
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
