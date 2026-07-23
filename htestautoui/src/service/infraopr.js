import $http from '@lattebank/webadmin-http';

export function getLayoutData() {
  return $http.get('/infraopr/ui-layout');
}

export const getWarmword = () => {
  return $http.get('/infraopr/ui-layout/warm-word');
};

export const getPermitMenus = () => {
  return $http.get('/infraopr/authpp-menus');
};
