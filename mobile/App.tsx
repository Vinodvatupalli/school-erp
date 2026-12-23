import React, { useState } from 'react';
import { SafeAreaView, StyleSheet, Text, TouchableOpacity, View } from 'react-native';

export default function App() {
  const [sharing, setSharing] = useState(false);

  return (
    <SafeAreaView style={styles.container}>
      <View style={styles.card}>
        <Text style={styles.title}>School ERP — Driver Trip</Text>
        <Text style={styles.subtitle}>Route: North Campus Express · Bus KA-01-AB-1234</Text>
        <TouchableOpacity
          style={[styles.button, sharing ? styles.buttonStop : styles.buttonStart]}
          onPress={() => setSharing((s) => !s)}
        >
          <Text style={styles.buttonText}>
            {sharing ? 'Stop Location Sharing' : 'Start Trip & Share GPS'}
          </Text>
        </TouchableOpacity>
      </View>
    </SafeAreaView>
  );
}

const styles = StyleSheet.create({
  container: { flex: 1, backgroundColor: '#f1f5f9', justifyContent: 'center', padding: 20 },
  card: { backgroundColor: '#fff', borderRadius: 12, padding: 24, gap: 12 },
  title: { fontSize: 20, fontWeight: '700', color: '#0f172a' },
  subtitle: { fontSize: 14, color: '#475569' },
  button: { paddingVertical: 14, borderRadius: 8, alignItems: 'center', marginTop: 8 },
  buttonStart: { backgroundColor: '#1e3a8a' },
  buttonStop: { backgroundColor: '#b91c1c' },
  buttonText: { color: '#fff', fontWeight: '600', fontSize: 16 },
});
