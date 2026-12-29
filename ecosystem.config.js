module.exports = {
  apps: [
    {
      name: 'document-service',
      script: 'java',
      args: '-jar target/document-service-1.0.0.jar',
      cwd: __dirname,
      env: {
        CONFIG_SERVER_URL: 'http://internal-config-lb.internal:8888',
        EUREKA_URL: 'http://registry-1.internal:8761/eureka/,http://registry-2.internal:8761/eureka/',
        MONGODB_URI: 'mongodb+srv://USER:PASS@CLUSTER.mongodb.net/document_db?retryWrites=true&w=majority',
        STORAGE_PROVIDER: 'AZURE_BLOB',
        AZURE_STORAGE_ACCOUNT_URL: 'https://YOUR_STORAGE_ACCOUNT.blob.core.windows.net',
        AZURE_STORAGE_CONTAINER: 'freight-documents',
      },
      autorestart: true,
      min_uptime: '10s',
      max_restarts: 20,
      restart_delay: 5000,
      max_memory_restart: '512M',
      out_file: '/var/log/pm2/document-service-out.log',
      error_file: '/var/log/pm2/document-service-error.log',
      merge_logs: true,
      time: true,
    },
  ],
};
