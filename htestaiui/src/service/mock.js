import $http from '@lattebank/webadmin-http';

export function getUserList() {
  return $http.get('/api/user/list');
}
