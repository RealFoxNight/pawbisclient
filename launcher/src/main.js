  encrypt: (s) => (safeStorage.isEncryptionAvailable() ? `enc:${safeStorage.encryptString(s).toString('base64')}` : `raw:${s}`),
  decrypt: (s) => (s.startsWith('enc:') ? safeStorage.decryptString(Buffer.from(s.slice(4), 'base64')) : s.replace(/^raw:/, '')),
});

const polar = new PawbisService({
  serverUrl: SERVER_URL,
  cacheDir: path.join(ROOT, 'cache', 'cosmetics'),
  account: async () => {
    const { selected } = store.listAccounts();