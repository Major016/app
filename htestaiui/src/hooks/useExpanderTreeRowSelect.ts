export const expandedTreeKeysFn = (data: any) => {
  let arr: any[] = [];
  let loop = (data: any) => {
    data.map((item: any, index: any) => {
      arr.push(item.key);
      if (item.children && item.children.length > 0) {
        loop(item.children)
      }
    })
  }
  loop(data);
  return arr
}
