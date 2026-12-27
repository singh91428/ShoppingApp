import {api} from '../lib/api';

export function useAdminOwnerCredentials() {
  const load=shopId=>api(`/api/admin/shops/${shopId}/owner`);
  const save=(shopId,values)=>api(`/api/admin/shops/${shopId}/owner`,{method:'PUT',body:JSON.stringify(values)});
  return {load,save};
}
