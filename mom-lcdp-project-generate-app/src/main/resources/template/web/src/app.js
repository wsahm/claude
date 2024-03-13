import { createApp } from 'ice';
import { request } from './request';

const appConfig = {
  app: {
    rootId: 'app',
  },
  router: {
    type: 'hash',
  },
};
createApp(appConfig);
