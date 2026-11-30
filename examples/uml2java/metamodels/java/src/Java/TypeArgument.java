/**
 */
package Java;

import org.eclipse.emf.ecore.EObject;

/**
 * <!-- begin-user-doc -->
 * A representation of the model object '<em><b>Type Argument</b></em>'.
 * <!-- end-user-doc -->
 *
 * <p>
 * The following features are supported:
 * </p>
 * <ul>
 *   <li>{@link Java.TypeArgument#getWildcard <em>Wildcard</em>}</li>
 *   <li>{@link Java.TypeArgument#getBound <em>Bound</em>}</li>
 * </ul>
 *
 * @see Java.JavaPackage#getTypeArgument()
 * @model
 * @generated
 */
public interface TypeArgument extends EObject {
	/**
	 * Returns the value of the '<em><b>Wildcard</b></em>' attribute.
	 * The default value is <code>"none"</code>.
	 * The literals are from the enumeration {@link Java.WildcardKind}.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the value of the '<em>Wildcard</em>' attribute.
	 * @see Java.WildcardKind
	 * @see #setWildcard(WildcardKind)
	 * @see Java.JavaPackage#getTypeArgument_Wildcard()
	 * @model default="none"
	 * @generated
	 */
	WildcardKind getWildcard();

	/**
	 * Sets the value of the '{@link Java.TypeArgument#getWildcard <em>Wildcard</em>}' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @param value the new value of the '<em>Wildcard</em>' attribute.
	 * @see Java.WildcardKind
	 * @see #getWildcard()
	 * @generated
	 */
	void setWildcard(WildcardKind value);

	/**
	 * Returns the value of the '<em><b>Bound</b></em>' containment reference.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * <!-- begin-model-doc -->
	 * Required for extends/super wildcards; the concrete type otherwise.
	 * <!-- end-model-doc -->
	 * @return the value of the '<em>Bound</em>' containment reference.
	 * @see #setBound(Type)
	 * @see Java.JavaPackage#getTypeArgument_Bound()
	 * @model containment="true"
	 * @generated
	 */
	Type getBound();

	/**
	 * Sets the value of the '{@link Java.TypeArgument#getBound <em>Bound</em>}' containment reference.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @param value the new value of the '<em>Bound</em>' containment reference.
	 * @see #getBound()
	 * @generated
	 */
	void setBound(Type value);

} // TypeArgument
