import {useCallback,useState} from 'react';
import {api} from '../lib/api';

export function useAdminShops() {
  const [shops,setShops]=useState([]);
  const [busy,setBusy]=useState(false);
  const [error,setError]=useState('');

  const load=useCallback(async()=>{
    setBusy(true);setError('');
    try { const records=await api('/api/admin/shops');setShops(records);return records; }
    catch(err) { setError(err.message);throw err; }
    finally { setBusy(false); }
  },[]);

  const save=useCallback(async(id,values)=>{
    setBusy(true);setError('');
    try {
      const saved=await api(id?`/api/admin/shops/${id}`:'/api/admin/shops',{method:id?'PUT':'POST',body:JSON.stringify(values)});
      setShops(current=>id?current.map(shop=>shop.id===saved.id?saved:shop):[saved,...current]);return saved;
    } catch(err) { setError(err.message);throw err; }
    finally { setBusy(false); }
  },[]);

  const remove=useCallback(async(id)=>{
    setBusy(true);setError('');
    try { await api(`/api/admin/shops/${id}`,{method:'DELETE'});setShops(current=>current.filter(shop=>shop.id!==id)); }
    catch(err) { setError(err.message);throw err; }
    finally { setBusy(false); }
  },[]);

  const renew=useCallback(async(id)=>{
    setBusy(true);setError('');
    try { const renewed=await api(`/api/admin/shops/${id}/renew`,{method:'POST'});setShops(current=>current.map(shop=>shop.id===id?renewed:shop));return renewed; }
    catch(err) { setError(err.message);throw err; }
    finally { setBusy(false); }
  },[]);

  return {shops,busy,error,setError,load,save,remove,renew};
}
