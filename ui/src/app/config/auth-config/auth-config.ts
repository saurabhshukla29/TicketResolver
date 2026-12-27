
import { provideHttpClient, withInterceptors } from '@angular/common/http';
import { authInterceptor } from '../../service/auth/auth';

export const authConfig = [
  provideHttpClient(withInterceptors([authInterceptor])),
]
