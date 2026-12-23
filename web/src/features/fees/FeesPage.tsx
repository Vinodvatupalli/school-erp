import React from 'react';
import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query';
import { Alert, Box, Button, Card, CircularProgress, Table, TableBody, TableCell, TableHead, TableRow } from '@mui/material';
import { api } from '../../api/client';
import { PageHeader } from '../../components/PageHeader';
import { StatusChip } from '../../components/StatusChip';

interface Invoice {
  id: string;
  studentId: string;
  title: string;
  netAmount: number;
  dueDate: string;
  status: string;
}

export const FeesPage: React.FC = () => {
  const qc = useQueryClient();
  const { data, isLoading, error } = useQuery({
    queryKey: ['invoices'],
    queryFn: () => api<Invoice[]>('/api/v1/invoices'),
  });

  const payCash = useMutation({
    mutationFn: (invoiceId: string) =>
      api('/api/v1/payments/orders', { method: 'POST', body: JSON.stringify({ invoiceId, provider: 'CASH' }) }),
    onSuccess: () => qc.invalidateQueries({ queryKey: ['invoices'] }),
  });

  return (
    <Box>
      <PageHeader title="Fees & Invoices" subtitle="Fee plans, invoices, and payment collection" />
      {isLoading && <CircularProgress />}
      {error && <Alert severity="error">{(error as Error).message}</Alert>}
      {data && (
        <Card sx={{ overflow: 'hidden' }}>
          <Table>
            <TableHead>
              <TableRow>
                <TableCell>Title</TableCell>
                <TableCell>Net Amount</TableCell>
                <TableCell>Due Date</TableCell>
                <TableCell>Status</TableCell>
                <TableCell align="right">Action</TableCell>
              </TableRow>
            </TableHead>
            <TableBody>
              {data.map((inv) => (
                <TableRow key={inv.id} hover>
                  <TableCell sx={{ fontWeight: 600 }}>{inv.title}</TableCell>
                  <TableCell sx={{ fontFamily: 'monospace', fontWeight: 600 }}>
                    ₹{inv.netAmount.toLocaleString()}
                  </TableCell>
                  <TableCell>{inv.dueDate}</TableCell>
                  <TableCell><StatusChip status={inv.status} /></TableCell>
                  <TableCell align="right">
                    {inv.status === 'PENDING' && (
                      <Button size="small" variant="outlined" onClick={() => payCash.mutate(inv.id)}>
                        Record Cash Payment
                      </Button>
                    )}
                  </TableCell>
                </TableRow>
              ))}
            </TableBody>
          </Table>
        </Card>
      )}
    </Box>
  );
};
