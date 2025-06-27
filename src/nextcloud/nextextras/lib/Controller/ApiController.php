<?php

declare(strict_types=1);

namespace OCA\NextExtras\Controller;

use OCA\OAuth2\Db\AccessTokenMapper;
use OCP\AppFramework\Http;
use OCP\AppFramework\Http\Attribute\ApiRoute;
use OCP\AppFramework\Http\Attribute\PublicPage;
use OCP\AppFramework\Http\DataResponse;
use OCP\AppFramework\Http\TemplateResponse;
use OCP\AppFramework\OCSController;
use OCP\IRequest;
use OC\Authentication\Token\IProvider as TokenProvider;
use OCP\IConfig;
use OCP\Http\Client\IClientService;
use Psr\Log\LoggerInterface;
use OCP\AppFramework\Utility\ITimeFactory;
use OCP\Security\ISecureRandom;
use OCP\IUser;
use OCP\IUserManager;

/**
 * @psalm-suppress UnusedClass
 */
class ApiController extends OCSController {

	public function __construct(
		string $appName,
		IRequest $request,
		private IConfig $config,
		private AccessTokenMapper $accessTokenMapper,
		private TokenProvider $tokenProvider,
		private ISecureRandom $random,
		private ITimeFactory $time,
		private IClientService $clientService,
		private IUserManager $userManager,
		private LoggerInterface $logger
	) {
		parent::__construct($appName, $request);
	}

	/**
	 * An example API endpoint
	 *
	 * @return DataResponse<Http::STATUS_OK, array{message: string}, array{}>
	 *
	 * 200: Data returned
	 */
	#[PublicPage]
	#[ApiRoute(verb: 'POST', url: '/api/token')]
	public function token($token, $nextcloudId): DataResponse  {
		$oauth2IntrospectUrl = $this->config->getAppValue($this->appName, 'oauth2_introspect_url');
		$oauth2ClientId = $this->config->getAppValue($this->appName, 'oauth2_client_id');
		$oauth2ClientSecret = $this->config->getAppValue($this->appName, 'oauth2_client_secret');
		$oauth2ValidateToken = $this->config->getAppValue($this->appName, 'oauth2_validate_token');

		if (!$token) {
			return new DataResponse(
				$data=['message' => "The token must be provided in the request."], $statuscode = 400);
		}
		if (!$nextcloudId) {
			return new DataResponse(
				$data=['message' => "The nextcloudId must be provided in the request."], $statuscode = 400);
		}
		if ($oauth2ValidateToken === 'true') {
			$client = $this->clientService->newClient();
			$options = [
				'body' => [
					'client_secret' => $oauth2ClientSecret,
					'client_id' => $oauth2ClientId,
					'token' => $token
				],
				'headers' => [
					'Content-Type' => 'application/x-www-form-urlencoded'],
				];
			$response = $client->post($oauth2IntrospectUrl,$options);
			$jsonResponse = json_decode($response->getBody());
			if ($jsonResponse->active) {
				$nextcloudId = "keycloak-".$jsonResponse->sub;
				
			} else {
				$this->logger->error("The token is not valid");
				return new DataResponse(
					$data=['message' => "The token is not valid"], $statuscode = 400);
			}
		} else {
			return $this->generateToken($token, $nextcloudId);
		}
	}

	public function generateToken($token, $nextcloudId): DataResponse  {
		$user = $this->userManager->get($nextcloudId);
		if (!$user) {
			$this->logger->error("The user '".$nextcloudId."' does not exist in nextcloud");
			return new DataResponse(
				$data=['message' => "The user '".$nextcloudId."' does not exist in nextcloud"], $statuscode = 400);
		} else {
			$token = $this->random->generate(72, ISecureRandom::CHAR_UPPER.ISecureRandom::CHAR_LOWER.ISecureRandom::CHAR_DIGITS);
			$appToken = $this->tokenProvider->generateToken($token, $nextcloudId, $nextcloudId, null, "backend");
			
			$expiresAt = $this->time->getTime() + 3600;
			$appToken->setExpires($expiresAt);
			$this->tokenProvider->updateToken($appToken);
			
			return new DataResponse(
				['access_token' => $token,
				'expires_at' => $expiresAt]
			);
		}
	}
}
