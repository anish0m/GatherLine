/**
 * Verified against the Spring Boot controllers and generated OpenAPI contract.
 * Keep unsupported portfolio capabilities explicit until the backend exposes them.
 */
export const verifiedBackendContract = {
  public: [
    'POST /users',
    'GET /users/{id}',
    'GET /users/{id}/summary',
    'GET /posts/{id}/likes',
    'GET /posts/{postId}/comments',
    'GET /posts/popular',
  ],
  authenticated: [
    'GET /feed?page={page}&size={size}',
    'POST /posts',
    'PATCH /posts/{id}',
    'DELETE /posts/{id}',
    'POST /users/{id}/follow',
    'DELETE /users/{id}/follow',
    'POST /posts/{id}/likes',
    'DELETE /posts/{id}/likes',
    'POST /posts/{postId}/comments',
    'PATCH /comments/{id}',
    'DELETE /comments/{id}',
  ],
  unsupportedInConnectedMode: [
    'browser login/session creation',
    'GET /posts/{id}',
    'public discovery post list',
    'member suggestions',
    'people search',
    'post search',
    'member post history',
    'follower/following list',
    'password change',
    'profile edit',
  ],
  statusMapping: {
    201: 'created',
    204: 'completed without a response body',
    400: 'invalid input or rejected business rule',
    401: 'credentials are missing or invalid',
    403: 'authenticated user is not allowed to perform the action',
    404: 'resource does not exist or was deleted',
    409: 'duplicate registration, follow, or like conflict',
  },
} as const
