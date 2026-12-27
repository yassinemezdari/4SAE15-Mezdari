import { HttpErrorResponse, HttpInterceptorFn } from '@angular/common/http';
import { catchError, throwError } from 'rxjs';

/** Affiche le message d'erreur renvoyé par l'API (400, 404, 409...). */
export const erreurInterceptor: HttpInterceptorFn = (req, next) =>
  next(req).pipe(
    catchError((err: HttpErrorResponse) => {
      alert(err.error?.message ?? 'Le serveur ne répond pas correctement. Réessayez plus tard.');
      return throwError(() => err);
    })
  );
