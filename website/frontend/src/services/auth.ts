import { api, ApiError, resetCsrf } from './api';

export const AuthService = {
  session() {
    return api<{authenticated:boolean; lockUntil:number; configured:boolean}>('/auth/session');
  },
  async login(password: string) {
    try {
      await api('/auth/session','POST',{ password });
      resetCsrf();
      return { authenticated:true, lockUntil:0, remaining:5 };
    } catch (error) {
      if (!(error instanceof ApiError)) throw error;
      if (error.details.code === 'locked' || error.details.code === 'invalid_password') {
        return {
          authenticated:false,
          lockUntil:Number(error.details.fields?.lockUntil ?? 0),
          remaining:Number(error.details.fields?.remaining ?? 0),
        };
      }
      throw error;
    }
  },
  async logout() {
    await api('/auth/session','DELETE');
    resetCsrf();
  },
};
