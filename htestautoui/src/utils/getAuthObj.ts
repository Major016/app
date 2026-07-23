const getAuthObj = (checkAuthority: any, authCodes: string[]) => {
  const getAuth = (code: string) =>
    checkAuthority((components: string[]) =>
      components.some((i) => i === code),
    );
  const authObj: any = {};
  authCodes.forEach((code: string) => {
    const key =
      code.split('-')[0] +
      code.split('-')[1].charAt(0).toUpperCase() +
      code.split('-')[1].slice(1);
    // eslint-disable-next-line @typescript-eslint/ban-ts-comment
    // @ts-ignore
    // authObj[key] = getAuth(code);
  });
  return {addTask: true};
};
export default getAuthObj;
